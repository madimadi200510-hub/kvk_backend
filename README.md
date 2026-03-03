# KVK (Квартира в кармане) — Backend API

Backend-часть приложения "Квартира в кармане". Предоставляет REST API для регистрации, авторизации, управления профилем и других функций в сфере недвижимости.

## 🛠 Технологии и стек

- **Java 21**
- **Spring Boot 3.5.x** (Web, Data JPA, Security, Validation, Mail, AMQP, OAuth2, Redis)
- **Gradle** — Сборка проекта
- **PostgreSQL** — Основная база данных
- **Redis** — Хранение черного списка JWT токенов и OTP кодов
- **RabbitMQ** — Асинхронная обработка событий (отправка email)
- **Flyway** — Миграции базы данных
- **JWT** (JSON Web Tokens) — Аутентификация
- **Swagger / OpenAPI** — Документация API

---

## 🚀 Как запустить проект локально

### 1. Предварительные требования
Убедитесь, что у вас установлены:
- [Java 21](https://jdk.java.net/21/) (JDK)
- [Docker](https://www.docker.com/products/docker-desktop/) (для PostgreSQL, Redis и RabbitMQ)

### 2. Запуск инфраструктуры (БД, Redis, RabbitMQ)
Убедитесь, что Docker запущен, и выполните в корне проекта:

```bash
docker-compose up -d
```
Это поднимет 3 контейнера:
- **PostgreSQL** — порт `5433`
- **Redis** — порт `6379`
- **RabbitMQ** — порты `5672` и `15672` (Management UI)

### 3. Настройка переменных окружения
Для работы сервиса email и других функций задайте переменные:
- `MAIL_USERNAME` — ваш email (например, Gmail)
- `MAIL_PASSWORD` — пароль приложения
- `JWT_SECRET` — секретный ключ для подписи токенов (опционально, есть значение по умолчанию)
- `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` — для Google OAuth (опционально)

> В проекте для удобства под Windows есть скрипт `run-local.ps1`, в котором можно прописать переменные для локальной разработки.

### 4. Запуск Spring Boot приложения

**Для Windows:**
```powershell
# Через скрипт (содержит переменные окружения):
.\run-local.ps1

# Или напрямую через Gradle:
.\gradlew.bat bootRun
```

**Для Linux/macOS:**
```bash
# Задайте переменные окружения через export, например:
# export MAIL_USERNAME="your-email"
# export MAIL_PASSWORD="your-password"
./gradlew bootRun
```

### 5. Проверка работоспособности
Приложение запускается на порту `8081`.

- **Swagger UI (Документация API):**
  [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
- **RabbitMQ Management UI:**
  [http://localhost:15672](http://localhost:15672) (login: `kvk_user`, password: `kvk_secret`)

---

## 🏗 Структура проекта
- `src/main/java/com/kvk/backend` — Исходный код
  - `/auth` — Авторизация, регистрация, JWT, SSO
  - `/user` — Управление пользователями и профилем
  - `/config` — Конфигурации Security, Swagger, RabbitMQ, Redis
  - `/mail` — Сервис отправки Email (через RabbitMQ)
  - `/security` — JWT фильтры, OAuth2 обработчики
  - `/exception` — Кастомные исключения (InputException)
  - `/util` — Утилиты (MessagesResource — локализация ошибок)
- `src/main/resources`
  - `application.yml` — Настройки Spring
  - `db/migration/` — SQL-миграции (Flyway)
  - `message_ru.properties` / `message_kk.properties` — Локализованные сообщения ошибок

## 📄 Миграции базы данных
При старте приложения Flyway автоматически применяет SQL-миграции из директории `src/main/resources/db/migration/`.
