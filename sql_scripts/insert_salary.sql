USE academic_erp;

INSERT INTO Departments (name, capacity) VALUES 
('Accounts', 10),
('Computer Science', 50),
('Electronics', 40);

INSERT INTO Employees (first_name, last_name, email, title, photograph_path, department, salary) VALUES 
('Archana', 'Admin', 'archana1609204@gmail.com', 'Accounts Officer', '/images/admin.png', 1, 60000.00),
('Thallapureddy', 'Archana', 'thallapureddyarchana@gmail.com', 'Faculty', '/images/archana.png', 2, 95000.00),
('Anita', 'Sharma', 'anita.sharma@iiitb.ac.in', 'Faculty', '/images/anita.png', 2, 110000.00),
('Vikram', 'Rao', 'vikram.rao@iiitb.ac.in', 'Faculty', '/images/vikram.png', 3, 105000.00);

INSERT INTO Employee_Salary (employee_id, payment_date, amount, description) VALUES 
(2, '2026-11-01', 95000.00, 'November 2026 Salary'),
(3, '2026-11-01', 110000.00, 'November 2026 Salary');