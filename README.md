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
| **Infrastructure** | Gradle, Docker, Docker Compose, Kubernetes, minikube, kubectl|

---

## 3. Архитектура

Frontend отправляет REST-запросы backend-приложению.

Backend содержит `controller`, `service` и `repository` слои.

Постоянные данные хранятся в PostgreSQL.

Для Kubernetes приложение развёртывается в локальном однодовом кластере minikube.

Spring Boot является stateless-компонентом и может масштабироваться независимо от PostgreSQL.

Конфигурация приложения передаётся через ConfigMap и Secret.

Постоянные данные PostgreSQL хранятся в PersistentVolumeClaim, поэтому пересоздание PostgreSQL Pod не приводит к потере данных.

```text
┌──────────────────────┐
│       Browser        │
│   HTML / CSS / JS    │
└──────────┬───────────┘
           │ HTTP / REST / Basic Auth
           ▼
    Spring Security
           │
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

Предварительно необходимо создать файл `.env` в корневом каталоге. Пример:
````
SPRING_APPLICATION_NAME=-NAME-

SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/-NAME-
SPRING_DATASOURCE_USERNAME=-NAME-
SPRING_DATASOURCE_PASSWORD=your_password

SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SPRING_LIQUIBASE_CHANGE_LOG=classpath:db/changelog/db.changelog-master.yaml

PORT=8080

APP_USERNAME=user
APP_PASSWORD=your_password

POSTGRES_DB=-NAME-
POSTGRES_USER=-NAME-
POSTGRES_PASSWORD=your_password

APP_PORT=8080
````

В `application.yml` есть путь к `.env`, при необходимости можно отредактировать:
````
spring:
  config:
    import: optional:file:./.env[.properties]
````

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

### Kubernetes / minikube

Включим minikube:

```bash
minikube start --driver=docker
```

Должны увидеть:
```
 Готово! kubectl настроен для использования кластера "minikube" и "default" пространства имён по умолчанию
```

Можно проверить еще статус minikube:
```bash
minikube status
```

Все должно быть Running. kubectl доступен.

Kubernetes manifests находятся в каталоге:

```bash
k8s/
```

Сборка приложения

```bash
./gradlew clean bootJar
```

Сборка Docker image

```bash
docker build -t sre-task-app:1.0 .
```

Загрузка image в minikube

```bash
minikube image load sre-task-app:1.0
```

Запуск PostgreSQL

```bash
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/postgres-pvc.yaml
kubectl apply -f k8s/postgres-service.yaml
kubectl apply -f k8s/postgres-deployment.yaml
```

Запуск приложения

```bash
kubectl apply -f k8s/app-deployment.yaml
kubectl apply -f k8s/app-service.yaml
```

Проверка состояния

```bash
kubectl get pods
```

Доступ к приложению через minikube

```bash
minikube service sre-task-app --url
```

Поднять VictoriaLogs:

```bash
kubectl port-forward svc/victoria-logs 9428:9428
```

UI VictoriaLogs по url: http://localhost:9428/select/vmui/

Масштабирование backend

```bash
kubectl scale deployment sre-task-app --replicas=3
```

После масштабирования `Service` распределяет запросы между несколькими Spring Boot Pod.

# 5. Обновление

Поменять версию образа в k8s/configmap и k8s/app-deployment

```bash
.\gradlew.bat bootJar
docker build -t sre-task-app:1.X .
minikube image load sre-task-app:1.X
kubectl set image deployment/sre-task-app app=sre-task-app:1.X
kubectl rollout status deployment/sre-task-app
```

Запуск виктории логс и приложения.

# 6. Ограничения

Приложение является учебным.
