package com.bajaj.hiring.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "SUBMISSION_RESULTS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SqlSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "SALARY")
    private BigDecimal salary;

    @Column(name = "NAME")
    private String name;

    @Column(name = "AGE")
    private Integer age;

    @Column(name = "DEPARTMENT_NAME")
    private String departmentName;

    @Column(name = "SUBMITTED_AT")
    private LocalDateTime submittedAt;
}
