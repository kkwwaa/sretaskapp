# SRE Task App

## 1. Доменная область

**SRE Task App** — простое клиент-серверное приложение для управления задачами.

Пользователь может создавать категории и задачи, просматривать их, редактировать и удалять.

### Основные сущности

| Сущность | Назначение |
|---|---|
| `Category` | Категория задачи |
| `Task` | Задача |

---

## 2. Технологический стек

| Часть приложения | Технологии |
|---|---|
| **Backend** | Kotlin, Spring Boot, Spring Web, Spring Data JPA, Hibernate |
| **Database** | PostgreSQL, Liquibase |
| **Frontend** | HTML, CSS, JavaScript, Fetch API |
| **Infrastructure** | Gradle, Docker, Docker Compose |

---

## 3. Архитектура

Frontend отправляет REST-запросы backend-приложению.

Backend содержит `controller`, `service` и `repository` слои.

Постоянные данные хранятся в PostgreSQL.

```text
┌──────────────────────┐
│       Browser        │
│   HTML / CSS / JS    │
└──────────┬───────────┘
           │ HTTP / REST
           ▼
┌──────────────────────┐
│     Spring Boot      │
│                      │
│     Controller       │
│         ↓            │
│       Service        │
│         ↓            │
│      Repository      │
└──────────┬───────────┘
           │ JPA
           ▼
┌──────────────────────┐
│     PostgreSQL       │
└──────────────────────┘
```

# 4. Запуск

## Локальный запуск

Необходимо запустить PostgreSQL, добавить заполненный .env в `/sretaskapp` и затем запустить приложение:

`./gradlew bootRun`

По умолчанию backend доступен по адресу: `http://localhost:8080`
Swager доступен по адресу: `http://localhost:8080/swagger-ui`

---

## Docker

Сборка JAR:

`./gradlew clean bootJar`

Запуск:

`docker compose up --build`

После запуска приложение доступно:

`http://localhost:8080`

---

# 5. Ограничения

Приложение является учебным.
