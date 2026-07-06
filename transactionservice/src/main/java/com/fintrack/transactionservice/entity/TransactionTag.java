package com.fintrack.transactionservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "transaction_tags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_id", nullable = false)
    private Long transactionId;

    @Column(name = "tag_id", nullable = false)
    private Long tagId;
}