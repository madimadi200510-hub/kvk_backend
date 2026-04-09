# Тестирование API (Роль: Contractor / Исполнитель)

Этот файл содержит список эндпоинтов и готовые JSON-пакеты для тестирования функциональности Исполнителя через Swagger.

---

## 🔐 Регистрация и Авторизация (Auth)

Прежде чем приступать к основным запросам, необходимо создать аккаунт и получить токен.

### Шаг 1: Регистрация
- **Метод**: `POST`
- **URL**: `/api/auth/register`
- **Payload**:
```json
{
  "email": "contractor@example.com",
  "password": "password123",
  "fullName": "Иван Исполнитель",
  "phone": "+77071112233",
  "requestedRole": "CONTRACTOR"
}
```

### Шаг 2: Верификация Email (OTP)
- **Метод**: `POST`
- **URL**: `/api/auth/verify-email`
- **Описание**: После регистрации на почту придет код (в консоли бэкенда можно найти `OTP code: 123456`).
- **Payload**:
```json
{
  "email": "contractor@example.com",
  "code": "123456"
}
```

### Шаг 3: Авторизация (Логин)
- **Метод**: `POST`
- **URL**: `/api/auth/login`
- **Payload**:
```json
{
  "email": "contractor@example.com",
  "password": "password123"
}
```
> [!IMPORTANT]
> Из ответа скопируйте `accessToken`. В Swagger нажмите кнопку **Authorize** вверху страницы и вставьте токен в формате: `Bearer ВАШ_ТОКЕН`.

---

## 🔍 Как узнать нужные ID?

### 1. ID Проектов для подачи заявок
- Чтобы найти проекты, открытые для торгов, используйте:
- **Метод**: `GET`
- **URL**: `/api/contractor/projects/bidding`
- *В ответе ищите `id` проекта.*

### 2. ID Ваших Проектов
- Список проектов, в которых вы уже участвуете (назначены или подали заявку):
- **Метод**: `GET`
- **URL**: `/api/contractor/projects`

### 3. ID Вашего Профиля
- Если нужно узнать свой ID или данные:
- **Метод**: `GET`
- **URL**: `/api/contractor/profile/me`

---

## 1. Профиль (Profile)

### Получить мой профиль
- **Метод**: `GET`
- **URL**: `/api/contractor/profile/me`

### Обновить аватар
- **Метод**: `PATCH`
- **URL**: `/api/contractor/profile/me/avatar`
- **Payload**:
```json
{
  "minioFileId": 1
}
```

---

## 2. Проекты и Дизайн (Projects & Design)

### Список доступных для торга проектов
- **Метод**: `GET`
- **URL**: `/api/contractor/projects/bidding`
- **Описание**: Список проектов со статусом `BIDDING`.

### Мои проекты
- **Метод**: `GET`
- **URL**: `/api/contractor/projects`

### Детали проекта
- **Метод**: `GET`
- **URL**: `/api/contractor/projects/{id}`

### Загрузить дизайн-проект
- **Метод**: `POST`
- **URL**: `/api/contractor/projects/{id}/design`
- **Payload**:
```json
{
  "fileIds": [101, 102]
}
```

---

## 3. Заявки и Переговоры (Bids & Negotiation)

### Подать заявку на проект
- **Метод**: `POST`
- **URL**: `/api/contractor/projects/{projectId}/bids`
- **Payload**:
```json
{
  "amount": 800000.0,
  "message": "Готовы выполнить работу качественно и в срок. Есть опыт подобных проектов."
}
```

### Мои заявки по конкретному проекту
- **Метод**: `GET`
- **URL**: `/api/contractor/projects/{projectId}/bids`

### Ответное предложение (Counter Bid)
- **Метод**: `POST`
- **URL**: `/api/contractor/bids/{parentBidId}/counter`
- **Описание**: Если заказчик предложил свою цену, вы можете отправить встречное предложение.
- **Payload**:
```json
{
  "newAmount": 750000.0,
  "message": "Согласен на небольшую скидку, но не ниже этой суммы."
}
```

### Принять встречное предложение заказчика
- **Метод**: `POST`
- **URL**: `/api/contractor/bids/{bidId}/accept-counter`

---

## 4. Этапы и Чек-листы (Stages & Checklists)

### Список этапов проекта
- **Метод**: `GET`
- **URL**: `/api/contractor/projects/{projectId}/stages`

### Детали этапа
- **Метод**: `GET`
- **URL**: `/api/contractor/stages/{stageId}`

### Чек-лист этапа
- **Метод**: `GET`
- **URL**: `/api/contractor/stages/{stageId}/checklists`

### Обновить пункт чек-листа
- **Метод**: `PATCH`
- **URL**: `/api/contractor/checklists/{checklistId}`
- **Payload**:
```json
{
  "status": "COMPLETED" 
}
```
*(Варианты статуса: `PENDING`, `COMPLETED`, `NA`)*

---

## 5. Работа и Отчетность (Action & Reports)

### Начать работу над этапом
- **Метод**: `POST`
- **URL**: `/api/contractor/stages/{stageId}/start`
- **Описание**: Переводит этап в статус `IN_PROGRESS`.

### Подать отчет по этапу
- **Метод**: `POST`
- **URL**: `/api/contractor/projects/{projectId}/reports`
- **Payload**:
```json
{
  "stageId": 123,
  "summary": "Первый этап завершен. Проведена черновая отделка, электрика разведена.",
  "imageIds": [201, 202],
  "checklist": [
    {
      "projectStageChecklistId": 456,
      "status": "COMPLETED",
      "comment": "Сделано в полном объеме",
      "photoIds": [301]
    }
  ]
}
```

### Отправить этап на проверку (Review)
- **Метод**: `POST`
- **URL**: `/api/contractor/stages/{stageId}/review`
- **Описание**: Вызывается после подачи всех необходимых отчетов, чтобы заказчик мог принять этап.

### Просмотр отчетов по этапу
- **Метод**: `GET`
- **URL**: `/api/contractor/projects/{projectId}/stages/{stageId}/reports`

---

## 6. Чат (Chat)

### Получить сообщения
- **Метод**: `GET`
- **URL**: `/api/contractor/projects/{projectId}/chat/messages`

### Отправить сообщение
- **Метод**: `POST`
- **URL**: `/api/contractor/projects/{projectId}/chat/messages`
- **Payload**:
```json
{
  "text": "Добрый день! Завтра завозим материалы, будем на объекте к 10:00."
}
```

---

## 7. Кошелек (Wallet)

### Сводка по кошельку
- **Метод**: `GET`
- **URL**: `/api/contractor/wallet/summary`
- **Описание**: Показывает заработанные средства, средства в холде (escrow) и доступные к выводу.

### История транзакций
- **Метод**: `GET`
- **URL**: `/api/contractor/wallet/history`

### Запрос на вывод средств
- **Метод**: `POST`
- **URL**: `/api/contractor/wallet/withdraw`
- **Описание**: Создаёт заявку на вывод средств из кошелька. Заявка отправляется на рассмотрение супервизору.
- **Payload**:
```json
{
  "amount": 50000.0
}
```
