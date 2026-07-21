# Todo List — Backend API

A Spring Boot 3 REST API (Java 21) for managing per-user todo items, backed by H2 (default) or MySQL, with BCrypt password hashing, global exception handling, and full DTO separation.

## Project Structure

```
backend/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/todo/todo_list/
    │   │   ├── config/         # PasswordEncoder bean
    │   │   ├── controller/     # REST endpoints
    │   │   ├── dto/            # Request/response objects
    │   │   ├── entity/         # JPA entities
    │   │   ├── enums/          # TodoStatus enum
    │   │   ├── exception/      # Custom exceptions + global handler
    │   │   ├── repository/     # Spring Data JPA repositories
    │   │   ├── service/        # Service interfaces + impls
    │   │   └── util/           # Entity <-> DTO mappers
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/               # Context load test
        └── resources/
            └── application.properties  # H2 config for tests
```

## How to run

### Step 1: Start the server

```bash
cd backend
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

By default it uses an **H2 in-memory database** — no MySQL setup required!

### Step 2: Use with MySQL (optional)

Set these environment variables before running:

```bash
set DB_URL=jdbc:mysql://localhost:3306/todo_db
set DB_DRIVER=com.mysql.cj.jdbc.Driver
set DB_USERNAME=root
set DB_PASSWORD=yourpassword
set DB_PLATFORM=org.hibernate.dialect.MySQLDialect
```

And create the database in MySQL:

```sql
CREATE DATABASE todo_db;
```

## API Reference

### Users

| Method | Endpoint            | Body                                       | Description           |
|--------|---------------------|--------------------------------------------|-----------------------|
| POST   | `/users/register`   | `{name, emailId, password, mobileNumber}`  | Register new user     |
| POST   | `/users/login`      | `{emailId, password}`                      | Login                 |
| GET    | `/users`            | —                                          | List all users        |
| GET    | `/users/{id}`       | —                                          | Get user by ID        |
| PUT    | `/users/{id}`       | `{name, emailId, mobileNumber}`            | Update user           |
| DELETE | `/users/{id}`       | —                                          | Delete user           |

### Todos

| Method | Endpoint                        | Body                              | Description                  |
|--------|---------------------------------|-----------------------------------|------------------------------|
| POST   | `/todos?userId={id}`            | `{title, description, dueDate}`   | Create todo (PENDING default) |
| GET    | `/todos?userId={id}`            | —                                 | All non-deleted todos         |
| GET    | `/todos/{id}`                   | —                                 | Get todo by ID                |
| PUT    | `/todos/{id}`                   | `{title, description, dueDate}`   | Update todo                   |
| PATCH  | `/todos/{id}/complete`          | —                                 | Mark todo as COMPLETED        |
| DELETE | `/todos/{id}`                   | —                                 | Soft-delete todo              |
| GET    | `/todos/pending?userId={id}`    | —                                 | Pending todos                 |
| GET    | `/todos/completed?userId={id}`  | —                                 | Completed todos               |
| GET    | `/todos/upcoming?userId={id}`   | —                                 | Todos due in the future       |
| GET    | `/todos/deleted?userId={id}`    | —                                 | Soft-deleted todos            |

## Running tests

```bash
cd backend
mvn test
```

Tests use H2 in-memory database automatically (no MySQL required).
