# KVK (Квартира в кармане) — Backend API

Backend-часть приложения "Квартира в кармане". Предоставляет REST API для регистрации, авторизации, управления профилем и других функций в сфере недвижимости.

## 🛠 Технологии и стек

- **Java 21**
- **Spring Boot 3.5.x** (Web, Data JPA, Security, Validation, Mail, AMQP, OAuth2, Redis)
- **PostgreSQL** — Основная база данных
- **Redis** — Хранение черного списка JWT токенов и OTP кодов
- **RabbitMQ** — Асинхронная обработка событий (отправка email)
- **Liquibase** — Миграции базы данных
- **JWT** (JSON Web Tokens) — Аутентификация
- **Swagger / OpenAPI** — Документация API

---

## 🚀 Как запустить проект локально

### 1. Предварительные требования
Для успешного запуска проекта убедитесь, что у вас установлены:
- [Java 21](https://jdk.java.net/21/) (JDK)
- [Docker](https://www.docker.com/products/docker-desktop/) (необходим для запуска БД, Redis и RabbitMQ)
- Maven (опционально, проект содержит `mvnw` обертку)

### 2. Запуск инфраструктуры (База данных, Redis, RabbitMQ)
Проект использует `docker-compose` для поднятия необходимых сервисов. Убедитесь, что Docker запущен, и выполните в корне проекта:

```bash
docker-compose up -d
```
Эта команда поднимет 3 контейнера:
- **PostgreSQL**: будет доступен на порту `5433`
- **Redis**: будет доступен на порту `6379`
- **RabbitMQ**: будет доступен на портах `5672` и `15672` (Management UI)

### 3. Настройка переменных окружения
Для корректной работы сервиса отправки email и других функций необходимо задать переменные окружения.
Примеры переменных:
- `MAIL_USERNAME` — ваш email (например, Gmail)
- `MAIL_PASSWORD` — пароль приложения
- `JWT_SECRET` — секретный ключ для подписи токенов (опционально, есть значение по умолчанию)
- `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` — для работы Google OAuth (опционально)

> В проекте для удобства запуска под Windows есть скрипт `run-local.ps1`, в котором можно временно прописать переменные для локальной разработки.

### 4. Запуск Spring Boot приложения
Вы можете запустить приложение, используя встроенный Maven Wrapper.

**Для Windows:**
Выполните скрипт (содержит переменные окружения и команду старта):
```powershell
.\run-local.ps1
```
Либо напрямую через Maven:
```cmd
.\mvnw.cmd spring-boot:run
```

**Для Linux/macOS:**
```bash
# задайте переменные окружения через export перед запуском, например:
# export MAIL_USERNAME="your-email"
# export MAIL_PASSWORD="your-password"
./mvnw spring-boot:run
```

### 5. Проверка работоспособности
Приложение по умолчанию запускается на порту `8081`.

- **Swagger UI (Документация API):**
  [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
- **RabbitMQ Management UI:**
  [http://localhost:15672](http://localhost:15672) (login: `kvk_user`, password: `kvk_secret`)

---

## 🏗 Структура проекта
- `src/main/java/com/kvk/backend` — Исходный код приложения
  - `/auth` — Логика авторизации, регистрации, JWT, SSO
  - `/user` — Управление сущностью пользователя, профилем
  - `/config` — Конфигурации Security, Swagger, RabbitMQ, Redis и т.д.
  - `/mail` — Сервис отправки Email сообщений (через RabbitMQ)
  - `/security` — Настройки JWT фильтров, OAuth2 обработчиков
- `src/main/resources`
  - `/application.yml` — Основной файл настроек Spring
  - `/db/changelog` — Файлы миграции базы данных (Liquibase)

## 📄 Миграции базы данных
При старте приложения Liquibase автоматически применяет новые изменения в базе данных из директории `src/main/resources/db/changelog`.
