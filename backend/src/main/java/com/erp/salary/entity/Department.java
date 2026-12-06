package com.erp.salary.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Departments")
@Data @NoArgsConstructor @AllArgsConstructor
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    private Integer departmentId;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private Integer capacity;
}