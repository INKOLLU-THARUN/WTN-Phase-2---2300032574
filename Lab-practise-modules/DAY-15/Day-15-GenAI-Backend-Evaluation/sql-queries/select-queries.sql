-- 1. Retrieve all students
SELECT * FROM students;
-- 2. Retrieve a student by ID
SELECT * FROM students WHERE student_id = 1;
-- 3. Find students by department
SELECT * FROM students WHERE department = 'CSE';
-- 4. Find students with a particular email
SELECT * FROM students WHERE email = 'asha@example.com';
-- 5. Students admitted after 2024-01-01
SELECT * FROM students WHERE admission_date > '2024-01-01';
