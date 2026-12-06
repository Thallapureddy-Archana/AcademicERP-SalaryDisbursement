USE academic_erp;

ALTER TABLE Employees 
ADD COLUMN salary DECIMAL(10, 2) NOT NULL DEFAULT 0.00;

ALTER TABLE Employees 
ADD CONSTRAINT chk_emp_salary CHECK (salary >= 0);

ALTER TABLE Employee_Salary 
ADD CONSTRAINT chk_disbursed_amount CHECK (amount > 0);