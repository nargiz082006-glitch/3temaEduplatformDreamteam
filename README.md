# EduPlatform — образовательная платформа
**Тема № 3.** Матмурат Наргиз Рустамкызы, Серикбаева Жанель, 24.250 Smart технологии.

## Первый запуск — без консоли
1. В DBeaver подключитесь к локальному PostgreSQL. Если базы `eduplatform` ещё нет, выполните `CREATE DATABASE eduplatform;` отдельным запросом с Auto-commit. Если она уже есть, используйте существующую.
2. Выберите соединение именно с базой `eduplatform` (Database в настройках соединения) и откройте SQL Editor. Откройте `sql/setup_eduplatform.sql` и выполните весь скрипт (Execute SQL Script, Alt+X в стандартной раскладке). Он создаёт отдельную схему `edu_platform` и демо-данные без удаления старых таблиц в public.
3. В IntelliJ IDEA: File → Open → папка EduPlatform (или pom.xml). Выберите JDK 17 или 21 и дождитесь импорта Maven.
4. Откройте **db.properties в корне проекта**. В строке `db.password=` после знака = укажите пароль PostgreSQL (тот, который используете в DBeaver); при необходимости измените порт и имя пользователя. Это техническая настройка один раз, не форма входа приложения. Файл исключён из Git.
5. Убедитесь, что Working directory конфигурации Run — корень EduPlatform. Запустите `src/main/java/eduplatform/Main.java` зелёной кнопкой. В приложении только логин и пароль.

## Демо-аккаунты
| Логин | Пароль | Роль |
|---|---|---|
| student | Edu2026! | Наргиз, студент |
| zhanel | Edu2026! | Жанель, студент |
| teacher | Edu2026! | преподаватель |
Кнопки «Демо» заполняют данные. Регистрация также доступна. Роль выбирается только при регистрации и затем читается из аккаунта. Для реальной образовательной системы право регистрации преподавателя должно подтверждаться администратором; здесь это учебный проект.

## Демонстрация
- Войдите как teacher → «Курсы» → новый курс, изменение, удаление. Откройте курс → «Добавить задание».
- Войдите как student → «Курсы» → запишитесь на курс → откройте задание → отправьте текстовый ответ.
- Войдите как teacher → «Работы и оценки» → выберите ответ → оцените его и добавьте комментарий.
- Войдите как student → «Работы и оценки» → баллы, средний процент по курсам; «Уведомления» отображают текущие результаты и задания.
- В DBeaver выполните запросы из `sql/defense_queries.sql` по отдельности. CRUD-пример использует ROLLBACK.

## Архитектура
```
eduplatform/
  Main.java
  domain/
    entity/       User, Student, Teacher, Role, Course, Assignment, Submission, Grade, Account
    repository/   AccountRepository, CourseRepository, AssignmentRepository, SubmissionRepository
    strategy/     GradingStrategy, PointGrading
    security/     PasswordHasher
    factory/      UserFactory
    exception/    EducationException
  application/
    dto/          Overview
    observer/     ChangePublisher
    usecase/      AuthService, LearningService
  infrastructure/
    config/       Application (composition root)
    datasource/   Database
    repository/   Jdbc + JDBC-репозитории по сущностям
    security/     Pbkdf2Hasher
  presentation/
    controller/   AuthController, LearningController
    ui/           LoginPanel, DashboardPanel, Theme, Artwork, CourseCards, Tables, FormDialog
    worker/       BackgroundTask
```
Presentation вызывает Application/usecase через контроллеры, usecase зависит от интерфейсов Domain, Infrastructure реализует их. Main только передаёт запуск Application, который собирает зависимости. SQL находится только в infrastructure/repository и sql. SwingWorker выполняет запросы и хеширование вне EDT.

- **ООП:** User → Student/Teacher; закрытые поля и полиморфный role(); сущности Course, Assignment, Submission, Grade.
- **Связи:** Course связан с преподавателем и Assignment через идентификаторы (ассоциация); Overview агрегирует списки отдельных сущностей; Submission содержит Grade (композиция); сервис зависит от портов репозиториев.
- **SOLID:** разные репозитории и сервисы, расширяемая стратегия оценивания, общий контракт User, узкие интерфейсы, внедрение зависимостей.
- **Паттерны:** Singleton (Database — конфигурация соединений, не одно открытое соединение); простая фабрика UserFactory; Strategy (PointGrading); Observer (ChangePublisher).
- **Коллекции:** List, ArrayList, Map, LinkedHashMap, Set, Iterator. Search удаляет несовпадающие курсы из копии списка, а courseAverages группирует оценки.
- **JDBC:** PreparedStatement и try-with-resources; ограничения PK/FK, UNIQUE, CHECK, триггер диапазона оценки; фильтры по идентификатору владельца.
- **Исключения:** EducationException, throw/throws/try-catch. Подробности ошибок JDBC сохраняются локально в logs/errors.log; экран входа не содержит технических полей.
- **Безопасность учебной версии:** PBKDF2-HMAC-SHA256 с индивидуальной солью, 210000 итераций, роли читаются из БД; локальный desktop-клиент требует доверенной среды и не является серверной production-системой.

## Проверки
В `src/test/java/eduplatform/SmokeTest.java` — автономный тест логики без PostgreSQL (запускается зелёной кнопкой из IDE как main). Реальные тесты JDBC и GUI на вашем компьютере выполняются по сценарию выше. Инструкции также в TESTING.md.

## GitHub
Создайте собственный репозиторий, загрузите исходники с pom.xml и sql. Не загружайте db.properties и logs. Ссылка на репозиторий добавляется после публикации.

Документация: https://docs.oracle.com/en/java/javase/17/docs/api/ • https://docs.oracle.com/javase/tutorial/uiswing/ • https://jdbc.postgresql.org/documentation/ • https://www.postgresql.org/docs/ • https://maven.apache.org/guides/getting-started/
