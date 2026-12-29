-- INNER JOIN
SELECT s.first_name, s.last_name, c.course_name, m.marks_obtained
FROM marks m INNER JOIN students s ON s.student_id = m.student_id
INNER JOIN courses c ON c.course_id = m.course_id;

-- LEFT JOIN
SELECT s.student_id, s.first_name, m.mark_id
FROM students s LEFT JOIN marks m ON m.student_id = s.student_id;

-- RIGHT JOIN
SELECT s.first_name, c.course_name
FROM marks m RIGHT JOIN courses c ON c.course_id = m.course_id
LEFT JOIN students s ON s.student_id = m.student_id;

-- Students with courses and marks
SELECT s.first_name, s.last_name, c.course_name, m.marks_obtained, m.maximum_marks
FROM students s INNER JOIN marks m ON m.student_id = s.student_id
INNER JOIN courses c ON c.course_id = m.course_id;

-- Course details and student count
SELECT c.course_name, COUNT(m.student_id) AS student_count
FROM courses c LEFT JOIN marks m ON m.course_id = c.course_id
GROUP BY c.course_id, c.course_name;
