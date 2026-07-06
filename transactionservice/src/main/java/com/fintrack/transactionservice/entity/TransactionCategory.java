package com.fintrack.transactionservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "transaction_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_id", nullable = false)
    private Long transactionId;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;
}
// all the users whos more than 10 k expeses