package com.erp.salary.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class DisburseRequest {
    @NotEmpty(message = "Select at least one faculty member")
    private List<Integer> employeeIds;

    @NotNull(message = "Payment date is required")
    private LocalDate paymentDate;

    // Optional override; if null, uses each faculty member's default base salary
    @Positive(message = "Amount must be greater than zero")
    private Double customAmount;

    @NotBlank(message = "Description is required")
    private String description;
}