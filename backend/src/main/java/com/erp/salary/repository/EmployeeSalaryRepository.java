package com.erp.salary.repository;

import com.erp.salary.entity.EmployeeSalary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmployeeSalaryRepository extends JpaRepository<EmployeeSalary, Integer> {
    List<EmployeeSalary> findByEmployee_EmployeeIdOrderByPaymentDateDesc(Integer employeeId);
    List<EmployeeSalary> findAllByOrderByPaymentDateDesc();
}