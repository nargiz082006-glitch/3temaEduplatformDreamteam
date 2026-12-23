-- Выполнять после setup_eduplatform.sql в базе eduplatform.
SET search_path TO edu_platform;

-- SELECT + JOIN: курсы и преподаватели
SELECT c.id,c.title,c.category,u.full_name AS teacher
FROM courses c JOIN users u ON c.teacher_id=u.id ORDER BY c.id;

-- JOIN четырёх таблиц: оценки студентов
SELECT s.full_name AS student,c.title AS course,t.title AS task,
       r.grade,t.max_points,r.feedback
FROM submissions r JOIN users s ON s.id=r.student_id
JOIN tasks t ON t.id=r.task_id JOIN courses c ON c.id=t.course_id
ORDER BY student,course,task;

-- GROUP BY, COUNT и AVG: успеваемость по курсам
SELECT c.title,COUNT(r.id) AS works,ROUND(AVG(r.grade),2) AS average_points
FROM courses c LEFT JOIN tasks t ON t.course_id=c.id
LEFT JOIN submissions r ON r.task_id=t.id GROUP BY c.id,c.title;

-- CRUD в транзакции: изменения не будут сохранены.
BEGIN;
INSERT INTO courses(title,description,category,teacher_id)
SELECT 'Демо CRUD','Временный курс','Тест',id FROM users WHERE login='teacher';
SELECT * FROM courses WHERE title='Демо CRUD';
UPDATE courses SET description='Изменённое описание'
WHERE title='Демо CRUD' AND category='Тест';
DELETE FROM courses WHERE title='Демо CRUD' AND category='Тест';
ROLLBACK;
