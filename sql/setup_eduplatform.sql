-- EduPlatform 2.0 | Матмурат Наргиз Рустамкызы, Серикбаева Жанель | 24.250 Smart технологии
-- В DBeaver сначала создайте БД eduplatform (или используйте имеющуюся).
-- Подключитесь к ней. Вставьте весь скрипт и выполните как SQL Script.
-- Отдельная схема edu_platform не удаляет и не изменяет таблицы предыдущей версии.
BEGIN;
CREATE SCHEMA IF NOT EXISTS edu_platform;
SET LOCAL search_path TO edu_platform;

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    password_hash TEXT NOT NULL,
    role VARCHAR(10) NOT NULL CHECK (role IN ('STUDENT', 'TEACHER'))
);
CREATE TABLE IF NOT EXISTS courses (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    teacher_id BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT
);
CREATE TABLE IF NOT EXISTS enrollments (
    course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    student_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    enrolled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (course_id, student_id)
);
CREATE TABLE IF NOT EXISTS tasks (
    id BIGSERIAL PRIMARY KEY,
    course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    deadline DATE NOT NULL,
    max_points INT NOT NULL CHECK (max_points BETWEEN 1 AND 100)
);
CREATE TABLE IF NOT EXISTS submissions (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
    student_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    answer TEXT NOT NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    grade INT CHECK (grade BETWEEN 0 AND 100),
    feedback TEXT,
    UNIQUE (task_id,student_id)
);
CREATE INDEX IF NOT EXISTS idx_courses_teacher ON courses(teacher_id);
CREATE INDEX IF NOT EXISTS idx_enrollments_student ON enrollments(student_id);
CREATE INDEX IF NOT EXISTS idx_tasks_course ON tasks(course_id);
CREATE INDEX IF NOT EXISTS idx_submissions_student ON submissions(student_id);

-- Дополнительная проверка целостности оценки, включая SQL-операции вне Java.
CREATE OR REPLACE FUNCTION check_submission_grade() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NEW.grade IS NOT NULL AND NEW.grade > (SELECT max_points FROM tasks WHERE id=NEW.task_id) THEN
        RAISE EXCEPTION 'Оценка превышает максимум задания' USING ERRCODE='23514';
    END IF;
    RETURN NEW;
END;
$$;
DROP TRIGGER IF EXISTS trg_submission_grade ON submissions;
CREATE TRIGGER trg_submission_grade BEFORE INSERT OR UPDATE OF grade,task_id ON submissions
FOR EACH ROW EXECUTE FUNCTION check_submission_grade();

-- Демо-аккаунты (одинаковый пароль Edu2026!; в таблице только PBKDF2-хеши).
INSERT INTO users(login,full_name,password_hash,role) VALUES
    ('student','Наргиз Матмурат','210000:L+RxiwzSY95nDXJTzNaZ5g==:+QA+A3LysNB/N5caM7WtnbKKfaKtTEK2zSoWFnJCqB0=','STUDENT'),    ('zhanel','Жанель Серикбаева','210000:1hpKV7DbRyKqNpIqbw3QOw==:PGccZ5RIsjVZfRYz8g8Lydsh2g5Og/JWDCq0gZ5gQtw=','STUDENT'),    ('teacher','Алия Сулейменова','210000:ZyjPvk0m7ZF86JOf4B4bTQ==:jy6jJjZMKlbW+Jr6KjsuzTWRDiHlvMiL5c5eOU+cIqM=','TEACHER')

ON CONFLICT (login) DO NOTHING;

-- Условие NOT EXISTS позволяет повторно выполнить скрипт без дублирования демо-курсов.
INSERT INTO courses(title,description,category,teacher_id)
SELECT v.title,v.description,v.category,u.id
FROM users u CROSS JOIN (VALUES
  ('Java и ООП','Классы, интерфейсы, наследование и разработка приложений на Java.','Программирование'),
  ('Основы машинного обучения','Изучаем данные, классификацию, регрессию и метрики качества.','Data Science'),
  ('Базы данных и SQL','Проектирование реляционных моделей, запросы и практические задачи.','Базы данных'),
  ('Проектирование интерфейсов','Создаём понятные и красивые интерфейсы для цифровых продуктов.','Дизайн')
) AS v(title,description,category)
WHERE u.login='teacher' AND NOT EXISTS (SELECT 1 FROM courses c WHERE c.teacher_id=u.id AND c.title=v.title);

INSERT INTO enrollments(course_id,student_id)
SELECT c.id,u.id FROM courses c JOIN users teacher ON teacher.id=c.teacher_id CROSS JOIN users u
WHERE teacher.login='teacher' AND u.login IN ('student','zhanel')
AND (u.login='zhanel' OR c.title IN ('Java и ООП','Основы машинного обучения','Базы данных и SQL'))
ON CONFLICT DO NOTHING;

INSERT INTO tasks(course_id,title,description,deadline,max_points)
SELECT c.id,v.title,v.description,CURRENT_DATE+v.days,v.max_points
FROM courses c JOIN users u ON u.id=c.teacher_id
CROSS JOIN (VALUES
 ('Java и ООП','Принципы ООП','Опишите четыре принципа ООП и приведите пример Java-класса.',7,100),
 ('Java и ООП','Коллекции Java','Сравните List, Set и Map и приведите примеры их использования.',12,100),
 ('Основы машинного обучения','Метрики классификации','Объясните Accuracy, Precision, Recall и F1 на одном примере.',9,100),
 ('Базы данных и SQL','Запросы JOIN','Напишите запрос, связывающий две таблицы по внешнему ключу.',5,100),
 ('Проектирование интерфейсов','Пользовательский сценарий','Опишите основные шаги пользователя при работе с образовательной платформой.',14,100)
) AS v(course_title,title,description,days,max_points)
WHERE u.login='teacher' AND c.title=v.course_title AND NOT EXISTS (SELECT 1 FROM tasks t WHERE t.course_id=c.id AND t.title=v.title);

INSERT INTO submissions(task_id,student_id,answer,grade,feedback)
SELECT t.id,u.id,v.answer,v.grade,v.feedback
FROM tasks t JOIN courses c ON c.id=t.course_id JOIN users teacher ON teacher.id=c.teacher_id
CROSS JOIN (VALUES
 ('student','Java и ООП','Принципы ООП','Инкапсуляция скрывает данные. Наследование переиспользует поведение. Полиморфизм позволяет менять реализацию. Абстракция выделяет главное.',96,'Отличный ответ!'),
 ('student','Базы данных и SQL','Запросы JOIN','SELECT c.title, t.title FROM courses c JOIN tasks t ON c.id=t.course_id;',92,'Верное соединение по внешнему ключу.'),
 ('zhanel','Java и ООП','Принципы ООП','Четыре принципа ООП помогают проектировать поддерживаемые приложения.',NULL,NULL),
 ('zhanel','Основы машинного обучения','Метрики классификации','Precision — доля верных положительных предсказаний; Recall — доля найденных положительных объектов.',NULL,NULL)
) AS v(login,course_title,task_title,answer,grade,feedback)
JOIN users u ON u.login=v.login
WHERE teacher.login='teacher' AND c.title=v.course_title AND t.title=v.task_title
ON CONFLICT (task_id,student_id) DO NOTHING;

COMMIT;

-- Проверка (парольные хеши намеренно не выводятся).
SELECT login,full_name,role FROM edu_platform.users ORDER BY id;
SELECT c.title, u.full_name AS teacher, COUNT(e.student_id) AS students
FROM edu_platform.courses c JOIN edu_platform.users u ON u.id=c.teacher_id
LEFT JOIN edu_platform.enrollments e ON e.course_id=c.id GROUP BY c.id,c.title,u.full_name ORDER BY c.id;
