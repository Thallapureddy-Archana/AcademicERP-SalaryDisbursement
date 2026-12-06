package com.erp.salary.service;

import com.erp.salary.dto.DisburseRequest;
import com.erp.salary.dto.UserProfileResponse;
import com.erp.salary.entity.Employee;
import com.erp.salary.entity.EmployeeSalary;
import com.erp.salary.repository.EmployeeRepository;
import com.erp.salary.repository.EmployeeSalaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaryService {

    private final EmployeeRepository employeeRepo;
    private final EmployeeSalaryRepository salaryRepo;

    public UserProfileResponse getCurrentUserProfile(String email) {
        Employee emp = employeeRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No employee record found for email: " + email));

        boolean isAdmin = "Accounts".equalsIgnoreCase(emp.getDepartment().getName());

        return new UserProfileResponse(
                emp.getEmployeeId(),
                emp.getFirstName() + " " + emp.getLastName(),
                emp.getEmail(),
                emp.getTitle(),
                emp.getDepartment().getName(),
                emp.getSalary(),
                isAdmin
        );
    }

    public List<Employee> getAllFaculty() {
        return employeeRepo.findAll();
    }

    public List<EmployeeSalary> getAllDisbursements() {
        return salaryRepo.findAllByOrderByPaymentDateDesc();
    }

    public List<EmployeeSalary> getMyDisbursements(String email) {
        Employee emp = employeeRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("No employee record found for email: " + email));
        return salaryRepo.findByEmployee_EmployeeIdOrderByPaymentDateDesc(emp.getEmployeeId());
    }

    @Transactional
    public List<EmployeeSalary> disburseSalaries(String adminEmail, DisburseRequest request) {
        UserProfileResponse caller = getCurrentUserProfile(adminEmail);
        if (!caller.isAdmin()) {
            throw new SecurityException("Access Denied: Only Accounts Department (Admin) can disburse salaries.");
        }

        List<EmployeeSalary> savedRecords = new ArrayList<>();
        for (Integer empId : request.getEmployeeIds()) {
            Employee emp = employeeRepo.findById(empId)
                    .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + empId));

            double payout = (request.getCustomAmount() != null) ? request.getCustomAmount() : emp.getSalary();

            EmployeeSalary record = new EmployeeSalary();
            record.setEmployee(emp);
            record.setPaymentDate(request.getPaymentDate());
            record.setAmount(payout);
            record.setDescription(request.getDescription());

            savedRecords.add(salaryRepo.save(record));
        }
        return savedRecords;
    }

    @Transactional
    public Employee updateEmployeeSalary(String adminEmail, Integer employeeId, Double newSalary) {
        UserProfileResponse caller = getCurrentUserProfile(adminEmail);
        if (!caller.isAdmin()) {
            throw new SecurityException("Access Denied: Only Accounts Department (Admin) can modify salaries.");
        }
        if (newSalary == null || newSalary < 0) {
            throw new IllegalArgumentException("Salary must be zero or positive.");
        }
        Employee emp = employeeRepo.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));
        emp.setSalary(newSalary);
        return employeeRepo.save(emp);
    }
}