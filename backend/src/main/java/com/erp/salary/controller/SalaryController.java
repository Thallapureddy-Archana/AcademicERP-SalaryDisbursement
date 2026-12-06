package com.erp.salary.controller;

import com.erp.salary.dto.DisburseRequest;
import com.erp.salary.dto.UserProfileResponse;
import com.erp.salary.entity.Employee;
import com.erp.salary.entity.EmployeeSalary;
import com.erp.salary.service.SalaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SalaryController {

    private final SalaryService salaryService;

    @GetMapping("/me")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        }
        try {
            String email = principal.getAttribute("email");
            UserProfileResponse profile = salaryService.getCurrentUserProfile(email);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getEmployees() {
        return ResponseEntity.ok(salaryService.getAllFaculty());
    }

    @GetMapping("/disbursements")
    public ResponseEntity<?> getDisbursements(@AuthenticationPrincipal OAuth2User principal) {
        String email = principal.getAttribute("email");
        UserProfileResponse profile = salaryService.getCurrentUserProfile(email);
        if (profile.isAdmin()) {
            return ResponseEntity.ok(salaryService.getAllDisbursements());
        } else {
            return ResponseEntity.ok(salaryService.getMyDisbursements(email));
        }
    }

    @PostMapping("/disburse")
    public ResponseEntity<?> disburse(@AuthenticationPrincipal OAuth2User principal,
                                      @Valid @RequestBody DisburseRequest request) {
        try {
            String email = principal.getAttribute("email");
            List<EmployeeSalary> result = salaryService.disburseSalaries(email, request);
            return ResponseEntity.ok(result);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/employees/{id}/salary")
    public ResponseEntity<?> updateSalary(@AuthenticationPrincipal OAuth2User principal,
                                          @PathVariable Integer id,
                                          @RequestBody Map<String, Double> body) {
        try {
            String email = principal.getAttribute("email");
            Employee updated = salaryService.updateEmployeeSalary(email, id, body.get("salary"));
            return ResponseEntity.ok(updated);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}