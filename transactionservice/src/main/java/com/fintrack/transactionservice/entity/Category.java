package com.fintrack.transactionservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;        // Food, Rent, Salary, Transport

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryType type;  // INCOME or EXPENSE

    @Column(name = "icon_code")
    private String iconCode;

    public enum CategoryType { INCOME, EXPENSE }
}