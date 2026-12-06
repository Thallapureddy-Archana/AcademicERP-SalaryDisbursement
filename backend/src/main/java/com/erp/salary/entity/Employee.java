package com.erp.salary.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Employees")
@Data @NoArgsConstructor @AllArgsConstructor
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Integer employeeId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String title;

    @Column(name = "photograph_path")
    private String photographPath;

    @ManyToOne
    @JoinColumn(name = "department", nullable = false)
    private Department department;

    @Column(nullable = false, columnDefinition = "DECIMAL(10,2)")
    private Double salary;
}