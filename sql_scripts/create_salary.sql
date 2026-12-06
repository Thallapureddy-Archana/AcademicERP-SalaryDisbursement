CREATE DATABASE IF NOT EXISTS academic_erp;
USE academic_erp;

CREATE TABLE IF NOT EXISTS Departments (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    capacity INT NOT NULL
);

CREATE TABLE IF NOT EXISTS Employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    title VARCHAR(50) NOT NULL,
    photograph_path VARCHAR(255),
    department INT NOT NULL,
    CONSTRAINT fk_emp_dept FOREIGN KEY (department) REFERENCES Departments(department_id)
);

CREATE TABLE IF NOT EXISTS Employee_Salary (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    payment_date DATE NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT fk_sal_emp FOREIGN KEY (employee_id) REFERENCES Employees(employee_id)
);