-- Execute only in a disposable test database. Destructive statements are intentionally conditional.
DELETE FROM marks WHERE mark_id = 5;
DELETE FROM students WHERE student_id = 4;
DELETE FROM courses WHERE course_id = 4;
