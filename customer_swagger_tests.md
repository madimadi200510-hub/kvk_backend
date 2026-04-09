# Тестирование API (Роль: Customer / Заказчик)

Этот файл содержит список эндпоинтов и готовые JSON-пакеты для тестирования функциональности Заказчика через Swagger.

---

## 🔐 Регистрация и Авторизация (Auth)

Прежде чем приступать к основным запросам, необходимо создать аккаунт и получить токен.

### Шаг 1: Регистрация
- **Метод**: `POST`
- **URL**: `/api/auth/register`
- **Payload**:
```json
{
  "email": "customer@example.com",
  "password": "password123",
  "fullName": "Алексей Заказчик",
  "phone": "+77015554433",
  "requestedRole": "CUSTOMER"
}
```

### Шаг 2: Верификация Email (OTP)
- **Метод**: `POST`
- **URL**: `/api/auth/verify-email`
- **Описание**: После регистрации на почту придет код (в консоли бэкенда можно найти `OTP code: 123456`).
- **Payload**:
```json
{
  "email": "customer@example.com",
  "code": "123456"
}
```

### Шаг 3: Авторизация (Логин)
- **Метод**: `POST`
- **URL**: `/api/auth/login`
- **Payload**:
```json
{
  "email": "customer@example.com",
  "password": "password123"
}
```
> [!IMPORTANT]
> Из ответа скопируйте `accessToken`. В Swagger нажмите кнопку **Authorize** вверху страницы и вставьте токен в формате: `Bearer ВАШ_ТОКЕН`.

---

## 🏗️ Управление проектами (Projects)

### 1. Создать новый проект
- **Метод**: `POST`
- **URL**: `/api/customer/projects`
- **Payload**:
```json
{
  "title": "Ремонт 3-комнатной квартиры в ЖК 'Асыл Тау'",
  "city": "ALMATY",
  "address": "ул. Егизбаева, 7",
  "description": "Нужен полный капитальный ремонт под ключ. Дизайн-проекта пока нет.",
  "budgetMin": 5000000.0,
  "budgetMax": 7000000.0,
  "roomCount": 3,
  "totalArea": 85.5,
  "propertyType": "new_building",
  "renovationState": "no_finish",
  "rooms": [
    { "name": "Гостиная", "area": 25.0 },
    { "name": "Кухня", "area": 15.0 },
    { "name": "Спальня 1", "area": 20.0 },
    { "name": "Спальня 2", "area": 15.0 },
    { "name": "Санузел", "area": 10.5 }
  ],
  "workTypes": ["walls", "ceiling", "floor", "tiles", "plumbing", "electricity"],
  "attachmentFileIds": []
}
```

### 2. Опубликовать проект (перевод в статус BIDDING)
- Сначала проект создается в статусе `DRAFT`. Чтобы подрядчики его увидели, нужно сменить статус.
- **Метод**: `PATCH`
- **URL**: `/api/customer/projects/{projectId}`
- **Payload**:
```json
{
  "status": "BIDDING"
}
```

### 3. Мои проекты
- **Метод**: `GET`
- **URL**: `/api/customer/projects`

### 4. Детали проекта
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}`

---

## 🤝 Заявки от подрядчиков (Bids)

### 1. Посмотреть заявки на проект
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/bids`

### 2. Принять заявку (Выбрать исполнителя)
- **Метод**: `POST`
- **URL**: `/api/customer/bids/{bidId}/accept`

### 3. Отклонить заявку
- **Метод**: `POST`
- **URL**: `/api/customer/bids/{bidId}/reject`

### 4. Сделать встречное предложение (Counter Bid)
- **Метод**: `POST`
- **URL**: `/api/customer/bids/{bidId}/counter`
- **Payload**:
```json
{
  "newAmount": 6000000.0,
  "message": "Мы готовы на такой бюджет. Подходит?"
}
```

---

## 📅 Этапы и Отчеты (Stages & Reports)

### 1. Просмотр этапов проекта
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/stages`

### 2. Просмотр отчетов по этапу
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/stages/{stageId}/reports`

---

## 💳 Платежи (Payments)

### 1. Инициализировать оплату (Escrow)
- **Метод**: `POST`
- **URL**: `/api/customer/payments/init`
- **Payload**:
```json
{
  "projectId": "ВАШ_PROJECT_UUID",
  "amount": 500000.0,
  "transactionType": "PAYMENT"
}
```
- *В ответе придет `redirectUrl`, по которому нужно перейти для оплаты.*

---

## 💬 Чат (Chat)

### 1. Получить сообщения
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/chat/messages`

### 2. Отправить сообщение
- **Метод**: `POST`
- **URL**: `/api/customer/projects/{projectId}/chat/messages`
- **Payload**:
```json
{
  "text": "Здравствуйте! Когда планируете начать демонтаж?"
}
```

---

## ⚖️ Споры (Disputes)

### 1. Открыть спор по проекту
- **Метод**: `POST`
- **URL**: `/api/customer/projects/{projectId}/disputes`
- **Payload**:
```json
{
  "reason": "Подрядчик не выходит на связь и сорвал сроки этапа 'Демонтаж'.",
  "evidenceFileIds": [401, 402]
}
```

### 2. Список споров по проекту
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/disputes`
