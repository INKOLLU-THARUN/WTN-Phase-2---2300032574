-- Student count by department
SELECT department, COUNT(*) AS student_count FROM students GROUP BY department;
-- Average marks per course
SELECT course_id, AVG(marks_obtained) AS average_marks FROM marks GROUP BY course_id;
-- Highest marks per course
SELECT course_id, MAX(marks_obtained) AS highest_marks FROM marks GROUP BY course_id;
-- Student count per course
SELECT course_id, COUNT(DISTINCT student_id) AS student_count FROM marks GROUP BY course_id;
-- Students whose average marks exceed 85
SELECT student_id, AVG(marks_obtained) AS average_marks
FROM marks GROUP BY student_id HAVING AVG(marks_obtained) > 85;
