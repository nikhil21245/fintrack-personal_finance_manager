package com.fintrack.report_service.batch;


import com.fintrack.report_service.entity.*;
import com.fintrack.report_service.feign.TransactionServiceClient;
import com.fintrack.report_service.kafka.event.ReportGeneratedEvent;
import com.fintrack.report_service.kafka.producer.ReportEventProducer;
import com.fintrack.report_service.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class ReportJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final ReportItemReader reportItemReader;
    private final ReportItemProcessor reportItemProcessor;
    private final ReportItemWriter reportItemWriter;
    private final ReportRepository reportRepository;
    private final MonthlySnapshotRepository snapshotRepository;
    private final BatchJobExecutionRepository batchJobExecutionRepository;
    private final TransactionServiceClient transactionServiceClient;
    private final ReportEventProducer reportEventProducer;
    private final JobLauncher jobLauncher;

    // Step — chunk size 10 means process 10 transactions at a time
    @Bean
    public Step reportStep() {
        return new StepBuilder("reportStep", jobRepository)
                .<TransactionServiceClient.TransactionDTO, ReportItem>chunk(10,
                        transactionManager)
                .reader(reportItemReader)
                .processor(reportItemProcessor)
                .writer(reportItemWriter)
                .build();
    }

    // Job — wraps the step
    @Bean
    public Job reportJob() {
        return new JobBuilder("monthlyReportJob", jobRepository)
                .start(reportStep())
                .build();
    }

    // Cron — runs at midnight on 1st of every month
    @Scheduled(cron = "0 0 1 * * *")
    public void runMonthlyReportJob() {
        log.info("Starting scheduled monthly report job");

        // Get distinct userIds from snapshots
        // In production: fetch from Auth Service via Feign
        List<Long> userIds = snapshotRepository.findAll()
                .stream()
                .map(MonthlySnapshot::getUserId)
                .distinct()
                .toList();

        for (Long userId : userIds) {
            generateReportForUser(userId);
        }
    }

    // Core logic — called by cron or manual trigger
    public void generateReportForUser(Long userId) {

        LocalDateTime now = LocalDateTime.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        // Track job start
        BatchJobExecution jobExec = BatchJobExecution.builder()
                .jobName("monthlyReportJob")
                .userId(userId)
                .startTime(now)
                .status(BatchJobExecution.JobStatus.STARTED)
                .build();
        batchJobExecutionRepository.save(jobExec);

        // Create Report record in PENDING state
        Report report = Report.builder()
                .userId(userId)
                .reportType(Report.ReportType.MONTHLY)
                .month(month)
                .year(year)
                .status(Report.ReportStatus.PENDING)
                .build();
        report = reportRepository.save(report);

        try {
            // Configure reader + processor with current context
            reportItemReader.setUserId(userId);
            reportItemProcessor.setReportId(report.getId());

            // Launch the batch job
            JobParameters params = new JobParametersBuilder()
                    .addLong("userId", userId)
                    .addLong("timestamp", System.currentTimeMillis())
                    .toJobParameters();

            jobLauncher.run(reportJob(), params);

            // Fetch summary from Transaction Service
            TransactionServiceClient.TransactionSummaryDTO summary =
                    transactionServiceClient.getTransactionSummary(userId);

            // Save MonthlySnapshot
            MonthlySnapshot snapshot = MonthlySnapshot.builder()
                    .userId(userId)
                    .month(month)
                    .year(year)
                    .totalIncome(summary.getTotalIncome())
                    .totalExpense(summary.getTotalExpense())
                    .netSavings(summary.getTotalIncome()
                            .subtract(summary.getTotalExpense()))
                    .build();
            snapshotRepository.save(snapshot);

            // Mark report READY
            report.setStatus(Report.ReportStatus.READY);
            report.setGeneratedAt(LocalDateTime.now());
            reportRepository.save(report);

            // Mark job COMPLETED
            jobExec.setStatus(BatchJobExecution.JobStatus.COMPLETED);
            jobExec.setEndTime(LocalDateTime.now());
            batchJobExecutionRepository.save(jobExec);

            // Publish Kafka event — Alert Service will notify user
            reportEventProducer.publishReportGenerated(
                    ReportGeneratedEvent.builder()
                            .reportId(report.getId())
                            .userId(userId)
                            .month(month)
                            .year(year)
                            .status("READY")
                            .build());

            log.info("Report generation completed for userId: {}", userId);

        } catch (Exception e) {
            log.error("Report generation failed for userId: {} error: {}",
                    userId, e.getMessage());

            report.setStatus(Report.ReportStatus.FAILED);
            reportRepository.save(report);

            jobExec.setStatus(BatchJobExecution.JobStatus.FAILED);
            jobExec.setEndTime(LocalDateTime.now());
            batchJobExecutionRepository.save(jobExec);
        }
    }
}