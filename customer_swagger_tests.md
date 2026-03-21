# Тестирование API (Роль: Customer)

Этот файл содержит список эндпоинтов и готовые JSON-пакеты для тестирования функциональности Заказчика через Swagger.

> [!IMPORTANT]
> Все значения вида `ВАШ_..._UUID` или `3fa85f64...` являются **заполнителями (placeholders)**. Вам необходимо заменить их на реальные ID из вашего Swagger.

---

## 🔍 Как узнать нужные ID?

### 1. Список всех пользователей (и их ID)
Если у вас есть доступ администратора, используйте:
- **Метод**: `GET`
- **URL**: `/api/admin/users`
*(В ответе ищите пользователей с ролью `CONTRACTOR`)*

**Логин администратора:**
- **Email**: `admin@kvk.app`
- **Пароль**: `ibK4IHj`

30236645-5c3c-4acd-a84b-b6a28b57c739
contarctor ID 
7b877382-18c9-4d67-b2a0-f6086cb0a96c
project id

"id": "7506fea3-677f-4b81-ac6c-0c3f3ab4e02e",
    "projectId": "7b877382-18c9-4d67-b2a0-f6086cb0a96c",
    "contractorId": "30236645-5c3c-4acd-a84b-b6a28b57c739",

### 2. ID Проекта (Project ID)
- После создания проекта через `POST /api/customer/projects`, заберите `id` из ответа.
- Или получите список своих проектов через `GET /api/customer/projects`.

### 3. ID Исполнителя (Contractor ID)
- В списке всех пользователей (см. пункт 1).
- В деталях проекта `GET /api/customer/projects/{id}`, если исполнитель уже назначен (поле `contractorId`).

### 4. ID Заявки, Этапа или Отчета
- **Bid ID**: Можно найти в списке заявок на проект (обычно через админку или при получении уведомлений).
- **Stage ID**: `GET /api/customer/projects/{projectId}/stages`.
- **Report ID**: `GET /api/customer/projects/{projectId}/stages/{stageId}/reports`.

---

---

## 1. Профиль (Profile)

### Получить мой профиль
- **Метод**: `GET`
- **URL**: `/api/customer/profile/me`
- **Описание**: Возвращает данные текущего авторизованного пользователя.

### Обновить аватар
- **Метод**: `PATCH`
- **URL**: `/api/customer/profile/me/avatar`
- **Payload**:
```json
{
  "minioFileId": 1
}
```

---

## 2. Проекты (Projects)

### Список моих проектов
- **Метод**: `GET`
- **URL**: `/api/customer/projects`
- **Описание**: Возвращает список всех проектов, созданных заказчиком.

### Получить проект по ID
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{id}`

### Создать новый проект
- **Метод**: `POST`
- **URL**: `/api/customer/projects`
- **Payload**:
```json
{
  "title": "Ремонт кухни в ЖК 'Нурлы Тау'",
  "city": "ALMATY",
  "address": "пр. Аль-Фараби 10",
  "description": "Полный ремонт кухни, включая замену плитки и электрики.",
  "budgetMin": 500000.0,
  "budgetMax": 1000000.0,
  "roomCount": 1,
  "totalArea": 15.5,
  "propertyType": "APARTMENT",
  "renovationState": "ROUGH",
  "rooms": [
    {
      "name": "Кухня",
      "area": 15.5
    }
  ],
  "workTypes": [
    "DEMOLITION",
    "ELECTRICAL",
    "PLUMBING"
  ]
}
```
id a5744a28-edee-41fb-9f3f-05a669c9da30

### Обновить проект
- **Метод**: `PATCH`
- **URL**: `/api/customer/projects/{id}`
- **Payload**:
```json
{
  "status": "IN_PROGRESS",
  "contractorId": "ВАШ_CONTRACTOR_UUID",
  "designApproved": true,
  "designStatus": "APPROVED",
  "comment": "Начинаем работу"
}
```

> [!TIP]
> Чтобы найти `contractorId`, можно создать заявку от имени исполнителя или посмотреть список пользователей в базе.
```

---

## 3. Заявки от исполнителей (Bids)

### Принять заявку
- **Метод**: `POST`
- **URL**: `/api/customer/bids/{bidId}/accept`

### Отклонить заявку
- **Метод**: `POST`
- **URL**: `/api/customer/bids/{bidId}/reject`

---

## 4. Этапы и Отчеты (Stages & Reports)

### Список этапов проекта
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/stages`

### Получить детали этапа по ID
- **Метод**: `GET`
- **URL**: `/api/customer/stages/{stageId}`

### Список задач (чек-лист) этапа
- **Метод**: `GET`
- **URL**: `/api/customer/stages/{stageId}/checklists`

### Внести предоплату за этап (Prepay)
- **Метод**: `POST`
- **URL**: `/api/customer/stages/{stageId}/prepay`
- **Описание**: Необходимо выполнить перед началом работ по этапу.

### Отчеты по конкретному этапу
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/stages/{stageId}/reports`

### Принять отчет
- **Метод**: `POST`
- **URL**: `/api/customer/reports/{reportId}/approve`

### Отправить на доработку
- **Метод**: `POST`
- **URL**: `/api/customer/reports/{reportId}/request-fix`
- **Payload**:
```json
{
  "comment": "Необходимо перекрасить стену, видны разводы."
}
```

### Добавить комментарий к отчету
- **Метод**: `POST`
- **URL**: `/api/customer/reports/{reportId}/comments`
- **Payload**:
```json
{
  "comment": "В целом выглядит хорошо, продолжаем."
}
```

### Разблокировать оплату за этап (Release)
- **Метод**: `POST`
- **URL**: `/api/customer/stages/{stageId}/release`

---

## 5. Чат и Споры (Chat & Disputes)

### Получить сообщения чата по проекту
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/chat/messages`

### Отправить сообщение
- **Метод**: `POST`
- **URL**: `/api/customer/projects/{projectId}/chat/messages`
- **Payload**:
```json
{
  "text": "Здравствуйте! Когда планируете начать работы по второму этапу?"
}
```

### Открыть спор по проекту
- **Метод**: `POST`
- **URL**: `/api/customer/projects/{projectId}/disputes`
- **Payload**:
```json
{
  "reason": "Исполнитель не выходит на связь более 3-х дней."
}
```

### Список споров по проекту
- **Метод**: `GET`
- **URL**: `/api/customer/projects/{projectId}/disputes`

---

## 6. Платежи (Payments)

### Рассчитать комиссию
- **Метод**: `GET`
- **URL**: `/api/customer/payments/{uid}/calculate-commission?bin8=12345678`

### Инициализировать оплату проекта
- **Метод**: `POST`
- **URL**: `/api/customer/payments/init`
- **Payload**:
```json
{
  "projectId": "a5744a28-edee-41fb-9f3f-05a669c9da30",
  "amount": 10000.0,
  "transactionType": "PAYMENT"
}
```

### Отмена транзакции (Void)
- **Метод**: `POST`
- **URL**: `/api/customer/payments/{uid}/void`
- **Описание**: Используйте `uid`, полученный при инициализации (Init).

### Подтверждение списания (Capture)
- **Метод**: `POST`
- **URL**: `/api/customer/payments/{uid}/capture`
- **Payload**:
```json
{
  "amount": 10000.0
}
```

---

## 7. Выплаты (Payouts)

### Проверить баланс
- **Метод**: `GET`
- **URL**: `/api/customer/payments/payouts/balance`

### Инициализировать выплату (Init Payout)
- **Метод**: `POST`
- **URL**: `/api/customer/payments/payouts/init`
- **Payload**:
```json
{
  "phone": "77071234567",
  "amount": 5000.0,
  "description": "Оплата за этап 1"
}
```

### Завершить выплату (Complete Payout)
- **Метод**: `POST`
- **URL**: `/api/customer/payments/payouts/{uid}/complete`
- **Описание**: Используйте `uid`, полученный из ответа `init` выплаты.

id a5744a28-edee-41fb-9f3f-05a669c9da30
{
  "uid": "77b12494-7194-4e6e-a9ac-e2d7453013ad",
  "paymentUrl": "https://s-pay.paylink.kz/invoice/77b12494-7194-4e6e-a9ac-e2d7453013ad",
  "status": null
}