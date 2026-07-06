package com.fintrack.transactionservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "tag_name", nullable = false)
    private String tagName;       // e.g. "vacation", "urgent", "emi"

    @Column(name = "color_code")
    private String colorCode;     // e.g. "#FF5733"
}