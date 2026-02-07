# 🏋️ GymTracker - Система учёта тренировок

Веб-приложение для отслеживания тренировок с функциями для учеников и тренеров.

## ⚡ Основные возможности

### Для учеников (USER):
- ✅ Создание и редактирование тренировок
- ✅ Добавление подходов с упражнениями, весом и повторениями
- ✅ Просмотр комментариев тренера
- ✅ Личная статистика и графики прогресса

### Для тренеров (ADMIN):
- ✅ Просмотр всех учеников и их тренировок
- ✅ Комментирование тренировок учеников
- ✅ Редактирование тренировок учеников
- ✅ Управление базой упражнений
- ✅ Общая статистика по всем ученикам

## 🛠️ Технологии

- **Backend:** Java 21, Spring Boot 3.2.2, Spring Security, Spring Data JPA
- **Frontend:** Thymeleaf, HTML5, CSS3
- **Database:** Microsoft SQL Server
- **Build Tool:** Maven

## 📋 Требования

- Java 21 или выше
- Maven 3.6+
- Microsoft SQL Server 2019+ (или SQL Server Express)
- IntelliJ IDEA / Eclipse / VS Code (опционально)

## 🚀 Установка и запуск

### 1. Клонировать репозиторий
```bash
git clone https://github.com/YOUR_USERNAME/gym-tracker.git
cd gym-tracker
```

### 2. Настроить базу данных

#### Вариант A: Автоматическая установка (SQL Server Management Studio)

1. Откройте SSMS
2. Выполните скрипт `database/schema.sql`
3. Выполните скрипт `database/sample-data.sql` (опционально, для тестовых данных)

#### Вариант B: Ручная установка
```sql
-- 1. Создать базу данных
CREATE DATABASE GymTracker;

-- 2. Создать пользователя
CREATE LOGIN gym_user WITH PASSWORD = 'YourStrongPassword123!';
CREATE USER gym_user FOR LOGIN gym_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON SCHEMA::dbo TO gym_user;

-- 3. Выполнить остальные команды из database/schema.sql
```

### 3. Настроить приложение

Скопируйте `application.properties.example` в `application.properties`:
```bash
cd src/main/resources
cp application.properties.example application.properties
```

Отредактируйте `application.properties`:
```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=GymTracker;encrypt=false;trustServerCertificate=true
spring.datasource.username=gym_user
spring.datasource.password=YourStrongPassword123!
```

### 4. Собрать и запустить
```bash
# Вернуться в корень проекта
cd ../../..

# Собрать проект
mvn clean install

# Запустить приложение
mvn spring-boot:run
```

Или через IntelliJ IDEA:
1. Открыть проект
2. Найти `GymTrackerApplication.java`
3. Нажать Run ▶️

### 5. Открыть в браузере
```
http://localhost:8080
```

## 👤 Тестовые пользователи

После выполнения `database/sample-data.sql`:

| Email | Пароль | Роль | Описание |
|-------|--------|------|----------|
| user1@mail.com | password | USER | Тестовый ученик |
| admin@gym.local | admin123 | ADMIN | Тренер/Администратор |

## 📁 Структура проекта
```
gym-tracker/
├── src/
│   ├── main/
│   │   ├── java/com/example/gymtracker/
│   │   │   ├── config/          # Конфигурация (Security, Web)
│   │   │   ├── domain/          # Entity классы (User, Workout, etc.)
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── repository/      # JPA репозитории
│   │   │   ├── security/        # Security компоненты
│   │   │   ├── service/         # Бизнес-логика
│   │   │   └── web/             # Controllers
│   │   └── resources/
│   │       ├── static/css/      # CSS стили
│   │       ├── templates/       # Thymeleaf шаблоны
│   │       └── application.properties
│   └── test/                    # Тесты
├── database/                    # SQL скрипты
│   ├── schema.sql              # Структура БД
│   └── sample-data.sql         # Тестовые данные
├── pom.xml                     # Maven конфигурация
└── README.md                   # Документация
```



1. Проверьте что приложение запустилось (порт 8080 свободен)
2. Откройте http://localhost:8080 (не https!)

## 📝 Разработка

### Добавить новое упражнение

1. Войти как ADMIN
2. Перейти в "Упражнения"
3. Нажать "+ Добавить упражнение"

### Создать нового тренера
```sql
-- Пароль будет "yourpassword"
INSERT INTO users (email, password_hash, role) 
VALUES ('trainer@example.com', '$2a$10$хеш_пароля', 'ADMIN');
```

Сгенерировать BCrypt хеш можно через `PasswordHashGenerator.java` в проекте.


