# SRE Task App

## 1. Доменная область

**SRE Task App** — простое клиент-серверное приложение для управления задачами.

Пользователь может создавать категории и задачи, просматривать их, редактировать и удалять.

### 1.1. Основные сущности

| Сущность | Назначение |
|---|---|
| `Category` | Категория задачи |
| `Task` | Задача |

---

## 2. Технологический стек

| Часть приложения | Технологии |
|---|---|
| **Backend** | Kotlin, Spring Boot, Spring Web, Spring Data JPA, Hibernate, Spring Security |
| **Database** | PostgreSQL, Liquibase |
| **Frontend** | HTML, CSS, JavaScript, Fetch API |
| **Infrastructure** | Gradle, Docker, Docker Compose, Kubernetes, minikube, kubectl, Helm |
| **Logging** | SLF4J, JSON logging, Vector, VictoriaLogs |
| **Metrics** | Spring Boot Actuator, Micrometer, postgres-exporter, VictoriaMetrics |

---

## 3. Архитектура

Frontend отправляет REST-запросы backend-приложению.

Backend содержит `controller`, `service` и `repository` слои. Постоянные данные хранятся в PostgreSQL.

Для Kubernetes приложение развёртывается в локальном однодовом кластере minikube.

Spring Boot является stateless-компонентом и может масштабироваться независимо от PostgreSQL. Сейчас используются три реплики приложения.

Конфигурация передаётся через ConfigMap и Secret. Данные PostgreSQL хранятся в PersistentVolumeClaim, поэтому пересоздание Pod не приводит к потере данных.

```text
Browser
   │ HTTP / Basic Auth
   ▼
Service (NodePort)
   │
   ▼
Spring Boot × 3
   │ Controller → Service → Repository
   ▼
PostgreSQL + PVC
```

### 3.1. Мониторинг

Дополнительно реализованы две системы мониторинга.

**Логирование:**

```text
Spring Boot
   ↓ JSON stdout
Kubernetes container logs
   ↓
Vector DaemonSet
   ↓
VictoriaLogs
   ↓
LogsQL / vmui
```

**Метрики:**

```text
Spring Boot × 3
   └─ Actuator + Micrometer (:8081)
                    │
PostgreSQL          │
   └─ postgres-exporter (:9187)
                    │
                    ▼
         Kubernetes Service Discovery
                    │ Pull каждые 15 секунд
                    ▼
             VictoriaMetrics
                    │
                    ▼
              MetricsQL / vmui
```

VictoriaLogs и VictoriaMetrics работают в том же minikube-кластере, что и приложение.

---
### 3.2. Доступ к интерфейсам

Port-forward запускается в отдельном окне PowerShell и работает, пока выполняется команда.

**Приложение**

```powershell
minikube service sre-task-app --url
```

**VictoriaMetrics**

```powershell
kubectl port-forward -n monitoring svc/vm-single-victoria-metrics-single-server 8428:8428
```
- [VMUI](http://localhost:8428/vmui/)
- [Scrape targets](http://localhost:8428/targets)

**VictoriaLogs**

```powershell
kubectl port-forward svc/victoria-logs 9428:9428
```
[UI](http://localhost:9428/select/vmui)

**Grafana**

```powershell
kubectl port-forward -n monitoring svc/grafana 3000:80
```

- [Grafana](http://localhost:3000)
- Логин: `admin`
- Пароль хранится в Kubernetes Secret `grafana`.

Получить пароль в PowerShell:

```powershell
$encoded = kubectl get secret grafana -n monitoring -o jsonpath="{.data.admin-password}"
[System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($encoded))
```

**Blackbox Exporter**

```powershell
kubectl port-forward svc/blackbox-exporter 19115:9115
```

- [Blackbox Exporter](http://localhost:19115/)

**vmalert**

```powershell
kubectl port-forward -n monitoring svc/sre-alerting-victoria-metrics-alert-server 18880:8880
```

- [vmalert: правила и состояния](http://localhost:18880/vmalert/groups)
- [vmalert: API правил](http://localhost:18880/api/v1/rules)
- [vmalert: уведомители](http://localhost:18880/vmalert/notifiers)

**Alertmanager**

```powershell
kubectl port-forward -n monitoring svc/sre-alerting-victoria-metrics-alert-alertmanager 19093:9093
```

- [Alertmanager](http://localhost:19093/)


### 3.3. Алерты

Правила находятся в `k8s/alerting/values.yaml`.

| Алерт | Условие |
|---|---|
| `ApplicationUnavailable` | `probe_success == 0` в течение 1 минуты |
| `HighBusinessErrorRate` | Более 5% внутренних ошибок, минимум 10 операций за 5 минут |
| `HighJvmHeapUsage` | Более 85% максимального JVM heap в течение 3 минут |
| `HikariConnectionWaiting` | Есть ожидающие соединения HikariCP более 1 минуты |

Обновление правил:

```powershell
helm upgrade sre-alerting vm/victoria-metrics-alert `
  -n monitoring `
  -f k8s/alerting/values.yaml
```

Если новые правила не загрузились:

```powershell
kubectl rollout restart deployment/sre-alerting-victoria-metrics-alert-server -n monitoring
kubectl rollout status deployment/sre-alerting-victoria-metrics-alert-server -n monitoring
```

---

## 4. Запуск

### 4.1. Конфигурация

Для локального запуска необходимо создать файл `.env` в корневом каталоге проекта.

Пример:

```dotenv
SPRING_APPLICATION_NAME=sre-task-app

SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/sre_task
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password

SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SPRING_LIQUIBASE_CHANGE_LOG=classpath:db/changelog/db.changelog-master.yaml

PORT=8080

APP_USERNAME=user
APP_PASSWORD=your_password

POSTGRES_DB=sre_task
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_password

APP_PORT=8080
```

В `application.yml` настроена загрузка `.env`:

```yaml
spring:
  config:
    import: optional:file:./.env[.properties]
```

Для алертинга так же необходимо добавить k8s/alerting/telegram-secret.local.yaml:
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: telegram-secret
  namespace: monitoring
type: Opaque
stringData:
  bot_token: "YOUR_TOKEN"
  chat_id: "YOUR_CHAT_ID"
```

```powershell
kubectl apply -f k8s/alerting/telegram-secret.local.yaml

helm upgrade --install sre-alerting vm/victoria-metrics-alert `
  -n monitoring `
  -f k8s/alerting/values.yaml
```

Для Kubernetes используются отдельные ConfigMap и Secret, а не локальный `.env`.

Перед первым запуском необходимо создать локальный `k8s/secret.yaml` с Secret `app-secret`, содержащим ключи `DB_PASSWORD`, `APP_USERNAME` и `APP_PASSWORD`.

Реальные пароли и `.env` нельзя добавлять в Git.

### 4.2. Локальный запуск

Запустить PostgreSQL, добавить заполненный `.env` в корень проекта и выполнить:

```powershell
.\gradlew.bat bootRun
```

Приложение доступно:

http://localhost:8080

Swagger UI:

http://localhost:8080/swagger-ui

Метрики Actuator, если включён management-порт `8081`:

http://localhost:8081/actuator/prometheus

### 4.3. Docker Compose

Сборка JAR:

```powershell
.\gradlew.bat clean bootJar
```

Запуск:

```powershell
docker compose up --build
```

Приложение будет доступно по адресу:

http://localhost:8080

PostgreSQL использует Docker volume для сохранения данных.

### 4.4. Kubernetes / minikube

**1. Запуск кластера**

```powershell
minikube start --driver=docker
minikube status
```

**2. Сборка приложения**

```powershell
.\gradlew.bat clean bootJar
docker build -t sre-task-app:1.Х .
minikube image load sre-task-app:1.Х
```

**3. PostgreSQL**

```powershell
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/postgres-pvc.yaml
kubectl apply -f k8s/postgres-service.yaml
kubectl apply -f k8s/postgres-deployment.yaml
```

В PostgreSQL Pod запускаются два контейнера:

- `postgres` — сама база данных, порт `5432`;
- `postgres-exporter` — экспорт технических метрик, порт `9187`.

Оба контейнера используют общую сеть Pod.

**4. Spring Boot**

```powershell
kubectl apply -f k8s/app-deployment.yaml
kubectl apply -f k8s/app-service.yaml
```

Проверка:

```powershell
kubectl rollout status deployment/sre-task-app
kubectl get pods,svc,pvc
```

Ожидается три реплики Spring Boot, PostgreSQL Pod `2/2 Running` и PVC в состоянии `Bound`.

**5. Доступ к приложению**

```powershell
minikube service sre-task-app --url
```

### 4.5. Запуск VictoriaLogs и Vector

Manifests находятся в каталогах:

```text
k8s/victoria-logs/
k8s/logging/
```

Запуск:

```powershell
kubectl apply -f k8s/victoria-logs/
kubectl apply -f k8s/logging/
```

Проверка:

```powershell
kubectl rollout status deployment/victoria-logs
kubectl rollout status daemonset/vector
kubectl get pods,svc,pvc
```

**Открыть интерфейс:**

```powershell
kubectl port-forward svc/victoria-logs 9428:9428
```

VictoriaLogs UI:

http://localhost:9428/select/vmui

### 4.6. Запуск VictoriaMetrics

VictoriaMetrics Single развёртывается через официальный Helm chart в namespace `monitoring`.

Конфигурация хранится в `k8s/victoria-metrics/values.yaml`.

**1. Подключение Helm-репозитория**

```powershell
helm repo add vm https://victoriametrics.github.io/helm-charts/
helm repo update
```

**2. Установка VictoriaMetrics**

```powershell
helm upgrade --install vm-single vm/victoria-metrics-single `
  -n monitoring `
  --create-namespace `
  -f k8s/victoria-metrics/values.yaml
```

**3. Проверка**

```powershell
helm list -n monitoring
kubectl get pods,svc,pvc -n monitoring
```

Ожидается работающий Pod VictoriaMetrics и PVC со статусом `Bound`.

**4. Открыть VictoriaMetrics**

```powershell
kubectl port-forward -n monitoring svc/vm-single-victoria-metrics-single-server 8428:8428
```

VictoriaMetrics UI:

http://localhost:8428/vmui

Состояние targets:

http://localhost:8428/targets

Сбор выполняется автоматически каждые 15 секунд.

### 4.7. Запуск Grafana

Grafana развёртывается через Helm в namespace `monitoring`. Используется для визуализации метрик приложения, PostgreSQL и пользовательского пробера.

Конфигурация хранится в `k8s/grafana/values.yaml`. Данные Grafana сохраняются в PVC.

**1. Подключение Helm-репозитория**

```powershell
helm repo add grafana-community https://grafana-community.github.io/helm-charts
helm repo update
```

**2. Установка Grafana**

```powershell
helm upgrade --install grafana grafana-community/grafana `
  -n monitoring `
  -f k8s/grafana/values.yaml
```

**3. Проверка**

```powershell
helm list -n monitoring
kubectl get pods,svc,pvc -n monitoring
```

Ожидается работающий Pod Grafana и PVC со статусом `Bound`.

**4. Подключение к Grafana**

```powershell
kubectl port-forward -n monitoring svc/grafana 3000:80
```

Веб-интерфейс доступен по адресу http://localhost:3000.

Логин — `admin`, пароль получается из Kubernetes Secret `grafana`.

**5. Источник данных**

В Grafana настроен источник данных `VictoriaMetrics` типа `Prometheus`.

Адрес внутри Kubernetes:

```text
http://vm-single-victoria-metrics-single-server.monitoring.svc.cluster.local:8428
```

Источник данных позволяет выполнять PromQL-запросы к метрикам, собранным VictoriaMetrics.

**6. Дашборды**

Создан дашборд **SRE Task App - Overview**

![Grafana - Overview SRE Task App](imgs/00-dashboard-full.png)

---

## 5. Логирование и метрики

### 5.1. Логирование

Spring Boot записывает структурированные JSON-логи в stdout контейнера.

Основные поля:

- `timestamp`, `level`, `message`;
- `service.name`, `service.version`;
- `event.action`, `task_id`, `category_id` — для бизнес-событий;
- Kubernetes metadata — добавляется Vector.

Vector работает как DaemonSet, читает файлы логов Pod и отправляет их в VictoriaLogs.

Просмотр логов напрямую:

```powershell
kubectl logs deployment/sre-task-app --tail=20
```

### 5.2. Экспорт метрик Spring Boot

Метрики реализованы с помощью Spring Boot Actuator и Micrometer Prometheus Registry.

Внутри каждого Application Pod используются два порта:

| Порт | Назначение |
|---|---|
| `8080` | REST API и frontend |
| `8081` | `/actuator/prometheus` |

Порт метрик не публикуется через пользовательский NodePort Service и предназначен для внутреннего сбора мониторингом.

**Технические метрики дефолтные**

### 5.3. Бизнес-метрики

Реализованы четыре собственные метрики для мониторинга бизнес-операций.

| Метрика | Тип | Назначение |
|---|---|---|
| `sre_business_operation_duration_seconds` | Timer + Histogram | Время выполнения операций, расчёт p95 |
| `sre_business_operations_total` | Counter | Количество операций и их результаты |
| `sre_business_operations_in_progress_seconds` | LongTaskTimer | Выполняющиеся операции |
| `sre_business_slow_operations_total` | Counter | Операции длительностью от 500 мс |

Метрики собираются для задач и категорий с использованием labels:

- `entity` — `task` или `category`;
- `operation` — `create`, `update`, `delete`, `get`, `list`;
- `outcome` — `success`, `conflict`, `not_found`, `error`.


### 5.4. Метрики PostgreSQL

Для PostgreSQL используется `postgres-exporter`, который предоставляет `/metrics` на порту `9187`.

## 6. Обновление проекта

### 6.1. Обновление Spring Boot приложения

Если изменили Kotlin-код, зависимости или конфигурацию приложения:

**1. Собрать JAR и Docker image с новым тегом**

```powershell
.\gradlew.bat bootJar
docker build -t sre-task-app:1.4 .
minikube image load sre-task-app:1.4
```

**2. Обновить manifests**

В `k8s/app-deployment.yaml` изменить:

```yaml
image: sre-task-app:1.4
```

Если изменилась версия сервиса в JSON-логах, обновить `service.version` в `k8s/configmap.yaml`.

**3. Применить изменения**

```powershell
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/app-deployment.yaml
kubectl rollout status deployment/sre-task-app
```

**4. Проверить**

```powershell
kubectl get pods -l app=sre-task-app
```

Ожидаются три Pod с новым image и состоянием `Running`.

Метрики Actuator и бизнес-метрики начнут экспортироваться автоматически после запуска новой версии.

Если изменился только ConfigMap, но Pod template не изменился, дополнительно требуется:

```powershell
kubectl rollout restart deployment/sre-task-app
```

### 6.2. Обновление Kubernetes-инфраструктуры

При изменении manifests можно повторно применять их:

```powershell
kubectl apply -f k8s/postgres-deployment.yaml
kubectl apply -f k8s/victoria-logs/
kubectl apply -f k8s/logging/
```

Если изменился только ConfigMap Vector, потребуется перезапуск DaemonSet:

```powershell
kubectl rollout restart daemonset/vector
```

Данные PostgreSQL и VictoriaLogs хранятся на PVC. При обновлении Pod существующие PVC удалять не нужно.

### 6.3. Обновление VictoriaMetrics

Если изменили `k8s/victoria-metrics/values.yaml`, применяем конфигурацию через Helm:

```powershell
helm upgrade --install vm-single vm/victoria-metrics-single `
  -n monitoring `
  -f k8s/victoria-metrics/values.yaml
```

Проверка:

```powershell
helm list -n monitoring
kubectl get pods,svc,pvc -n monitoring
```

При обычном обновлении приложения переустанавливать VictoriaMetrics и VictoriaLogs не требуется.

## 7. Ограничения

Приложение является учебным и развёртывается в локальном minikube-кластере.
