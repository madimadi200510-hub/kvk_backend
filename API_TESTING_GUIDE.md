# KVK Backend — Руководство по тестированию API

**Swagger UI:** https://kvk-remont.kz/swagger-ui/index.html#/

> Для защищённых эндпоинтов: нажмите 🔒 **Authorize** → вставьте `Bearer <access_token>`

---

## 1. Authentication ✅

**Роль:** Все (публичные эндпоинты)

### Регистрация

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 1 | `POST` | `/api/auth/register` | `{"email":"test@mail.com","password":"123456","fullName":"Test","requestedRole":"CUSTOMER"}` | 200 — accessToken, refreshToken |
| 2 | `POST` | `/api/auth/register` | Пустой email | 400 — validation error |
| 3 | `POST` | `/api/auth/register` | Пароль < 6 символов | 400 — validation error |
| 4 | `POST` | `/api/auth/register` | Уже существующий email | 400 — user_already_exists |

### OTP верификация

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 5 | `POST` | `/api/auth/verify-email` | `{"email":"test@mail.com","code":"123456"}` | 200 — Email verified |
| 6 | `POST` | `/api/auth/verify-email` | Неверный код | 400 — invalid_otp |
| 7 | `POST` | `/api/auth/resend-code` | `{"email":"test@mail.com"}` | 200 — OTP code resent |

### Логин

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 8 | `POST` | `/api/auth/login` | `{"email":"admin@kvk.app","password":"ibK4IHj"}` | 200 — токены + user |
| 9 | `POST` | `/api/auth/login` | Неверный пароль | 401 — Неверный email или пароль |

### Токены

| # | Метод | URL | Body/Header | Ожидание |
|---|-------|-----|-------------|----------|
| 10 | `POST` | `/api/auth/refresh` | `{"refreshToken":"<token>"}` | 200 — новые токены |
| 11 | `POST` | `/api/auth/logout` | Header: `Authorization: Bearer <token>` | 200 — Logged out |

### Текущий пользователь 🔒

| # | Метод | URL | Ожидание |
|---|-------|-----|----------|
| 12 | `GET` | `/api/auth/me` | 200 — данные пользователя |
| 13 | `GET` | `/api/auth/me` (без токена) | 403 — Forbidden |

### Сброс пароля

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 14 | `POST` | `/api/auth/forgot-password` | `{"email":"user@mail.com"}` | 200 — Reset code sent |
| 15 | `POST` | `/api/auth/verify-reset-code` | `{"email":"user@mail.com","code":"654321"}` | 200 — Code verified |
| 16 | `POST` | `/api/auth/reset-password` | `{"email":"user@mail.com","code":"654321","newPassword":"newpass"}` | 200 — Password reset |

### Смена пароля 🔒

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 17 | `PATCH` | `/api/auth/password` | `{"oldPassword":"old","newPassword":"new"}` | 200 — Password changed |

### Админ 🔒 ADMIN

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 18 | `POST` | `/api/auth/assign-role` | `{"userId":"<uuid>","role":"CONTRACTOR"}` | 200 — Role assigned |
| 19 | `POST` | `/api/auth/activate/{userId}` | — | 200 — User activated (SUPERVISOR/ADMIN) |

---

## 2. Customer 🔒 CUSTOMER

**Подготовка:** Залогиньтесь как CUSTOMER → получите токен → Authorize

### Profile (Профиль)

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 20 | `GET` | `/api/customer/profile/me` | — | 200 — профиль (email, fullName, role) |
| 21 | `PATCH` | `/api/customer/profile/me/avatar` | `{"minioFileId":1}` | 200 — Avatar updated |

### Projects (Проекты)

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 22 | `POST` | `/api/customer/projects` | 👇 см. ниже | 200 — созданный проект |
| 23 | `GET` | `/api/customer/projects` | — | 200 — список проектов |
| 24 | `GET` | `/api/customer/projects/{id}` | — | 200 — проект по ID |
| 25 | `PATCH` | `/api/customer/projects/{id}` | 👇 см. ниже | 200 — обновлённый проект |
  
**Создание проекта (#22):**
```json
{
  "title": "Ремонт квартиры",
  "address": "г. Алматы, ул. Абая 10",
  "description": "Полный ремонт 3-комнатной квартиры",
  "budgetMin": 500000,
  "budgetMax": 1500000
}
```

**Обновление проекта (#25):**
```json
{
  "status": "IN_PROGRESS",
  "comment": "Начинаем работы"
}
```

### Bids (Заявки)

> ⚠️ Нужна существующая заявка от Contractor

| # | Метод | URL | Ожидание |
|---|-------|-----|----------|
| 26 | `POST` | `/api/customer/bids/{bidId}/accept` | 200 — заявка принята |
| 27 | `POST` | `/api/customer/bids/{bidId}/reject` | 200 — заявка отклонена |

### Stages (Этапы)

| # | Метод | URL | Ожидание |
|---|-------|-----|----------|
| 28 | `GET` | `/api/customer/projects/{projectId}/stages` | 200 — список этапов |
| 29 | `POST` | `/api/customer/stages/{stageId}/release` | 200 — оплата подтверждена |

### Reports (Отчёты)

| # | Метод | URL | Body | Ожидание |
|---|-------|-----|------|----------|
| 30 | `GET` | `/api/customer/projects/{projectId}/stages/{stageId}/reports` | — | 200 — список отчётов |
| 31 | `POST` | `/api/customer/reports/{reportId}/approve` | — | 200 — отчёт утверждён |
| 32 | `POST` | `/api/customer/reports/{reportId}/request-fix` | `{"comment":"Доработать"}` | 200 — запрос доработки |
| 33 | `POST` | `/api/customer/reports/{reportId}/comments` | `{"comment":"Комментарий"}` | 200 — комментарий добавлен |

### Заглушки (stub endpoints)

| # | Метод | URL | Ответ |
|---|-------|-----|-------|
| 34 | `POST` | `/api/customer/payments/escrow` | "Payment Escrowed" |
| 35 | `POST` | `/api/customer/payments/release` | "Payment Released" |
| 36 | `POST` | `/api/customer/projects/{id}/disputes` | "Dispute Opened" |
| 37 | `GET` | `/api/customer/projects/{id}/chat/messages` | "Messages" |
| 38 | `POST` | `/api/customer/projects/{id}/chat/messages` | "Message Sent" |

---

## 3. Contractor 🔒 CONTRACTOR

> TODO: Добавить после тестирования Customer

---

## 4. Supervisor 🔒 SUPERVISOR

> TODO: Добавить после тестирования Contractor

---

## 5. Admin 🔒 ADMIN

> TODO: Добавить после тестирования Supervisor

---

## 6. Common (Minio, Notifications) 🔒 Все

> TODO: Добавить после тестирования Admin

---

## Тестовые аккаунты

| Роль | Email | Пароль |
|------|-------|--------|
| ADMIN | `admin@kvk.app` | `ibK4IHj` |
| CUSTOMER | Зарегистрировать через `/api/auth/register` | — |
| CONTRACTOR | Зарегистрировать + активировать | — |
| SUPERVISOR | Зарегистрировать + активировать (ADMIN) | — |
