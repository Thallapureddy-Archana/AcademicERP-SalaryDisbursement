package com.erp.salary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class UserProfileResponse {
    private Integer employeeId;
    private String fullName;
    private String email;
    private String title;
    private String department;
    private Double baseSalary;
    private boolean isAdmin;
}