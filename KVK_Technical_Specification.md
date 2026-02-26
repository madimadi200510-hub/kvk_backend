Вот полный Markdown-документ. Скопируйте его и сохраните как `KVK_Technical_Specification.md`:

```markdown
# ТЕХНИЧЕСКОЕ ЗАДАНИЕ (TECHNICAL SPECIFICATION)
## КВК — "Квартира в кармане"
### Миграция: React Web (Lovable) → Flutter Mobile (iOS/Android)

**Версия:** 1.0  
**Дата:** 18 февраля 2026  
**Исполнитель:** Flutter Developer (с опытом React)  
**Бэкенд:** Supabase (PostgreSQL)  
**Целевая платформа:** Flutter 3.x (iOS/Android)

---

## 1. АРХИТЕКТУРА СИСТЕМЫ

### 1.1. Общая схема
```
┌─────────────────┐      ┌──────────────────┐      ┌─────────────────┐
│   Flutter App   │──────│   Supabase       │──────│   External      │
│   (iOS/Android) │      │   (BaaS)         │      │   Services      │
└────────┬────────┘      └────────┬─────────┘      └─────────────────┘
         │                        │
         │ 1. REST/Realtime       │ 2. Edge Functions
         │ 2. Auth (JWT)          │    • Paylink API
         │ 3. Storage             │    • FCM Push
         │ 4. Realtime WS         │    • AI (Whisper/SD)
```

### 1.2. Для React-разработчика: парадигма Flutter
| React Concept | Flutter Equivalent | Пояснение |
|--------------|-------------------|-----------|
| `useState` | `StatefulWidget` + `setState` или `Riverpod`/`Bloc` | В Flutter нет хуков, есть виджеты с состоянием |
| `useEffect` | `initState`, `didUpdateWidget`, `dispose` | Жизненный цикл виджета явный |
| Context API | `InheritedWidget` или `Riverpod` (рекомендуется) | Глобальное состояние через state management |
| React Router | `Navigator 2.0` (GoRouter) | Декларативная навигация с deep linking |
| LocalStorage | `SharedPreferences` (Hive для сложных данных) | Кроссплатформенное хранилище |
| fetch/axios | `Supabase Flutter Client` | Официальный SDK с realtime |
| Tailwind | `ThemeData` + custom widgets | Темизация через Material 3 |

---

## 2. БЭКЕНД (SUPABASE) — ПОЛНАЯ СПЕЦИФИКАЦИЯ

### 2.1. Схема базы данных (Core Tables)

#### **auth.users** (Управляется Supabase)
Стандартная таблица аутентификации. Поля: `id`, `email`, `encrypted_password`, `email_confirmed_at`.

#### **public.users** (Профили)
```sql
id: uuid (PK)
auth_id: uuid (FK → auth.users)
email: text (unique)
full_name: text
phone: text
avatar_url: text
role: text (legacy, deprecated)
created_at: timestamp
is_verified: boolean
```

#### **public.user_roles** (RBAC - Role Based Access Control)
```sql
id: uuid (PK)
user_id: uuid (FK → auth.users)
role: enum ('customer', 'contractor', 'supervisor', 'admin')
created_at: timestamp
```
**Важно:** Один пользователь может иметь одну роль. Админы назначаются вручную через SQL.

#### **public.projects** (Проекты ремонта)
```sql
id: uuid (PK)
client_id: uuid (FK → users)
contractor_id: uuid (FK → users, nullable)
supervisor_id: uuid (FK → users, nullable)
title: text
address: text
description: text
property_type: enum ('new_building', 'secondary')
renovation_state: enum ('finished', 'pre_finished', 'no_finish') -- для новостроек
rooms: jsonb -- ['kitchen', 'bathroom', 'bedroom']
renovation_scope: enum ('full', 'partial')
work_types: jsonb -- ['walls', 'ceiling', 'floor', 'tiles', 'plumbing', 'electricity']
materials_from: enum ('customer', 'contractor')
deadline_date: date
budget: decimal(15,2)
ai_design_paid: boolean default false
ai_design_payment_id: uuid (nullable)
prepayment_percent: integer -- 10, 15, 20, 30
prepayment_amount: decimal(15,2)
escrow_amount: decimal(15,2)
status: enum ('draft', 'active', 'paused', 'completed', 'cancelled', 'bidding')
design_urls: jsonb -- массив URL референсов
created_at: timestamp
```

#### **public.project_stages** (Этапы работ)
```sql
id: uuid (PK)
project_id: uuid (FK)
title: text -- "Демонтаж", "Черновые работы"
stage_order: integer
status: enum ('pending', 'in_progress', 'under_review', 'completed')
review_comment: text
deadline: timestamp
created_at: timestamp
```

#### **public.stage_checklists** (Шаблоны чек-листов)
```sql
id: uuid (PK)
stage_type: enum ('demolition', 'rough_work', 'electrical_plumbing', 'finishing', 'final_inspection')
item_order: integer
title: text -- "Снятие обоев"
description: text
is_required: boolean default true
category: text -- "Стены", "Пол"
```

#### **public.project_stage_checklists** (Инстансы чек-листов)
```sql
id: uuid (PK)
project_stage_id: uuid (FK)
template_id: uuid (FK → stage_checklists)
status: enum ('pending', 'completed', 'na')
completed_at: timestamp
completed_by: uuid (FK → users)
```

#### **public.daily_reports** (Ежедневные отчеты)
```sql
id: uuid (PK)
project_id: uuid (FK)
stage_id: uuid (FK)
contractor_id: uuid (FK)
report_date: date
summary_text: text (max 500 chars)
voice_transcript: text
voice_url: text
photos: jsonb -- массив URLs
created_at: timestamp
```

#### **public.report_checklist_items** (Выполненные пункты чек-листа в отчете)
```sql
id: uuid (PK)
report_id: uuid (FK)
checklist_item_id: uuid (FK)
status: enum ('completed', 'partial', 'not_started')
comment: text (max 200)
photos: jsonb
```

#### **public.payments** (Платежи/Эскроу)
```sql
id: uuid (PK)
project_id: uuid (FK)
stage_id: uuid (FK, nullable)
amount: decimal(15,2)
status: enum ('pending', 'held', 'released', 'refunded', 'awaiting_confirmation')
payment_type: enum ('prepayment', 'stage_payment', 'ai_design', 'promotion')
paylink_invoice_id: text (nullable)
paylink_order_id: text (nullable)
paylink_payload: jsonb
created_at: timestamp
paid_at: timestamp
```

#### **public.messages** (Чат)
```sql
id: uuid (PK)
project_id: uuid (FK)
sender_id: uuid (FK → users)
content: text (moderated)
image_url: text (nullable)
is_moderated: boolean default false
moderation_flags: jsonb
created_at: timestamp
read_at: timestamp
```

#### **public.contractor_profiles** (Расширенный профиль исполнителя)
```sql
id: uuid (PK)
user_id: uuid (FK)
specialization: text[] -- ['electrical', 'plumbing']
experience_years: integer
rating: decimal(3,2) -- 0.00 - 5.00
description: text
work_mode: enum ('solo', 'team') default 'solo'
phone_secondary: text
rating_by_category: jsonb -- {"electrical": 4.5, "plumbing": 4.0}
ranking_position: integer
is_available_for_work: boolean default true
promotion_expires_at: timestamp
registered_at: timestamp
```

### 2.2. Row Level Security (RLS) — Критически важно

**Принцип:** Данные изолированы по ролям и проектам.

```sql
-- Пример политики для projects
CREATE POLICY "Users see own projects" ON projects
FOR SELECT USING (
  auth.uid() = client_id OR 
  auth.uid() = contractor_id OR 
  auth.uid() = supervisor_id OR
  has_role(auth.uid(), 'admin')
);

-- Функция проверки членства в проекте
CREATE FUNCTION is_project_member(project_id uuid) RETURNS boolean AS $$
BEGIN
  RETURN EXISTS (
    SELECT 1 FROM projects 
    WHERE id = project_id AND (
      client_id = auth.uid() OR 
      contractor_id = auth.uid() OR 
      supervisor_id = auth.uid()
    )
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
```

### 2.3. Edge Functions (Serverless)

**Назначение:** Бизнес-логика, интеграции, вебхуки.

1. **paylink-webhook** — Прием webhook от Paylink (платежи)
2. **push-notifier** — Отправка FCM уведомлений
3. **ai-design** — Интеграция с Replicate (Stable Diffusion) + Whisper
4. **moderation** — Проверка сообщений на мат/контакты (можно на клиенте, но лучше здесь)

---

## 3. ФРОНТЕНД АРХИТЕКТУРА (FLUTTER)

### 3.1. Структура проекта (Clean Architecture)
```
lib/
├── core/
│   ├── constants/         # Цвета, API endpoints
│   ├── theme/            # ThemeData (Construction Orange)
│   ├── errors/           # Exception handling
│   └── utils/            # Date formatting, validators
├── data/
│   ├── datasources/      # Supabase client wrappers
│   ├── models/           # DTO (fromJson/toJson)
│   └── repositories/     # Impl of domain repos
├── domain/
│   ├── entities/         # Чистые модели (Project, User)
│   ├── repositories/     # Abstract interfaces
│   └── usecases/         # Бизнес-логика (Login, CreateProject)
├── presentation/
│   ├── blocs/            # Business Logic Components (Bloc pattern)
│   ├── providers/        # Riverpod providers (для React-разработчика: аналог Context)
│   ├── pages/            # Screens (LoginPage, DashboardPage)
│   └── widgets/          # UI components (atomic design)
└── main.dart
```

### 3.2. State Management (Riverpod — рекомендуется)
Для разработчика с React:
- `StateProvider` = `useState`
- `FutureProvider` = `useEffect` + fetch
- `StreamProvider` = `useEffect` + realtime subscription
- `StateNotifier` = `useReducer` или Redux

Пример:
```dart
// Аналог AuthContext из React
final authProvider = StateNotifierProvider<AuthNotifier, User?>((ref) {
  return AuthNotifier();
});

// Аналог useQuery (TanStack Query)
final projectsProvider = FutureProvider.family<List<Project>, String>((ref, userId) async {
  final repo = ref.watch(projectRepositoryProvider);
  return repo.getUserProjects(userId);
});
```

### 3.3. Навигация (GoRouter)
**Deep Linking** обязателен для пуш-уведомлений:
```dart
GoRouter(
  routes: [
    GoRoute(path: '/', builder: (context, state) => RoleBasedDashboard()),
    GoRoute(path: '/project/:id', builder: ...),
    GoRoute(path: '/chat/:projectId', builder: ...),
    GoRoute(path: '/payment/callback', builder: ...), // для Paylink
  ],
)
```

---

## 4. МОДУЛИ СИСТЕМЫ (Детальная спецификация)

### 4.1. Аутентификация (Auth Module)

**Текущее состояние (React):** Тестовый режим (bypass), роли выбираются вручную.  
**Целевое (Flutter):** Полная безопасность + 2FA для админа.

**Flow:**
1. **Email/Password** → Supabase Auth
2. **Role Selection** (при первом входе) → запись в `user_roles`
3. **2FA для Admin** → TOTP (используй пакет `otp` или `google_authenticator`)

**Flutter Implementation:**
- `supabase_flutter` package
- `GoTrue` client для сессий
- Автоматический refresh токена (SDK делает из коробки)

### 4.2. Проекты (Project Module)

**Создание проекта (6 шагов):**
1. **Локация**: GPS + ручной ввод (Yandex Maps SDK или 2GIS SDK для Flutter)
2. **Тип жилья**: Новостройка (состояние) / Вторичка
3. **Помещения**: Multi-select чипсы (Комнаты)
4. **Ремонт**: Полный/Частичный (чекбоксы видов работ)
5. **Бюджет**: Слайдер + AI оценка (mock сейчас, потом ML)
6. **Дизайн**: Загрузка фото / AI генерация (платная услуга 5000₸)

**AI Дизайн (Mock → Real):**
- **Сейчас:** Заглушка (hardcoded ответ)
- **Интеграция:** 
  - Whisper API (голос → текст)
  - Stable Diffusion API (Replicate.com) или локальная модель
  - Стоимость: ~$0.04/генерация

### 4.3. Платежи (Payment Module)

**Интеграция:** Paylink (test: s-core.paylink.kz, prod: api.paylink.kz)

**Flow:**
1. Создание invoice (Edge Function)
2. Открытие WebView или переход в браузер (Paylink page)
3. Webhook callback → обновление статуса в БД
4. Эскроу: Деньги заморожены до подтверждения технадзором

**Flutter:** `webview_flutter` или `url_launcher` для редиректа.

### 4.4. Чат с модерацией (Chat Module)

**Модерация (Client-side + Server-side):**
- Regex для телефонов: `\+?7\d{10}` → замена на `[скрыто]`
- Regex для email: стандартный → `[скрыто]`
- Bad words filter (список в assets/bad_words.json)
- **Исключение:** Admin может писать что угодно (проверка роли)

**Realtime:**
```dart
supabase.from('messages')
  .stream(primaryKey: ['id'])
  .eq('project_id', projectId)
  .listen((data) { ... });
```

### 4.5. Камера и Фото (Camera Module)

**Использование:**
- **Заказчик:** AI дизайн (фото помещения), чат
- **Исполнитель:** Daily reports (мин. 3 фото + геотег), чат
- **Геотег:** `geolocator` package + EXIF metadata

**Flutter Packages:**
- `camera` (официальный) для съемки
- `image_picker` (галерея)
- `image_compression_flutter` (сжатие до 2MB перед загрузкой)
- `photo_view` (просмотр)

**Upload to Supabase Storage:**
```dart
await supabase.storage.from('stage-photos').upload(
  'project_id/filename.jpg',
  file,
  fileOptions: FileOptions(contentType: 'image/jpeg'),
);
```

### 4.6. Пуш-уведомления (Push Module)

**Инфраструктура:**
- **FCM** (Firebase Cloud Messaging) для Android/iOS
- **APNs** (через FCM) для iOS
- **Supabase Realtime** как fallback (in-app уведомления)

**Flutter:** `firebase_messaging` package

**Триггеры (когда отправлять):**
- Новое сообщение в чате (получатель не в чате)
- Этап одобрен (исполнителю)
- Новый проект назначен (исполнителю)
- Daily report submitted (заказчику и технадзору)
- Оплата получена

**Edge Function для отправки:**
```typescript
// Supabase Edge Function
const { data } = await supabase.functions.invoke('push-notifier', {
  body: { user_id: 'uuid', title: 'Новое сообщение', body: '...' }
});
```

---

## 5. ИНТЕГРАЦИИ: МОК vs РЕАЛЬНОЕ

| Компонент | Статус в React | Flutter Действие | Примечание |
|-----------|---------------|------------------|------------|
| **Auth** | Bypass (test mode) | Реальный Supabase Auth | Нужна 2FA для админа |
| **Paylink** | Mock | Интеграция API | Тестовые креды есть (Shop ID: 911) |
| **AI Design** | Mock (hardcoded image) | Интеграция Replicate/Whisper | Ключи нужно получить |
| **Push** | Не реализовано | FCM + APNs | Нужен Firebase проект |
| **Camera** | Заглушка | Реальная камера + геолокация | Permissions в AndroidManifest/iOS Info.plist |
| **Maps** | Отсутствует | Yandex Maps SDK или 2GIS | Для адресов и геолокации |
| **Moderation** | Клиентская цензура | Клиент + Edge Function | Список слов в JSON |

---

## 6. ROADMAP РАЗРАБОТКИ (Последовательность)

### Phase 1: Core (2 недели)
1. Настройка проекта Flutter, подключение Supabase
2. Архитектура (Riverpod/Bloc, GoRouter)
3. Auth (Login/Register/Role selection)
4. Базовый Dashboard для всех ролей

### Phase 2: Customer Flow (2 недели)
1. Создание проекта (6 шагов)
2. Загрузка фото / Camera
3. AI Design (Mock сначала)
4. Выбор исполнителя

### Phase 3: Contractor Flow (2 недели)
1. Профиль исполнителя (редактирование)
2. Daily Reports (форма + камера + чек-листы)
3. Timeline view
4. Wallet/Finance view

### Phase 4: Supervisor & Admin (2 недели)
1. Инспекция этапов (фото галерея, approve/reject)
2. Арбитраж (споры)
3. Admin Dashboard (Analytics)
4. 2FA для админа

### Phase 5: Integrations (2 недели)
1. Paylink интеграция (WebView + Webhooks)
2. FCM Push Notifications
3. Chat moderation (bad words filter)
4. Maps (адреса)

### Phase 6: Polish (1 неделя)
1. i18n (Kazakh, English)
2. Offline mode (кеширование)
3. Тестирование на устройствах
4. Release (App Store / Google Play)

---

## 7. ВАЖНЫЕ ТЕХНИЧЕСКИЕ ДЕТАЛИ

### 7.1. Offline Mode (Критично для строек)
- Используй `sqflite` (SQLite) для локального кеша
- Queue для фото (если нет сети → сохранить локально → отправить при появлении)
- `connectivity_plus` для проверки соединения

### 7.2. Безопасность
- **Никогда** не храни API ключи в коде (используй `--dart-define` или Remote Config)
- RLS политики должны быть строгими (проверь перед релизом)
- Certificate pinning для Paylink (опционально)

### 7.3. Производительность
- Pagination для списков (Supabase `range()`)
- Image caching (`cached_network_image`)
- Lazy loading для чатов (пагинация по 50 сообщений)

---

## 8. CHECKLIST ДЛЯ РАЗРАБОТЧИКА

**Перед началом:**
- [ ] Установлен Flutter 3.x, Dart 3.x
- [ ] Создан Firebase проект (для FCM)
- [ ] Доступ к Supabase (креды предоставлены заказчиком)
- [ ] Получены API ключи Paylink (test + prod)
- [ ] Зарегистрированы аккаунты developer (Apple/Google)

**В процессе:**
- [ ] Реализована обработка ошибок Supabase (AuthException, PostgrestException)
- [ ] Настроены Deep Links (для payment callback)
- [ ] Проверена работа камеры на реальном устройстве (не эмулятор!)
- [ ] Проверена модерация чата (мат заменяется на ***)
- [ ] Реализован pull-to-refresh в списках

**Перед сдачей:**
- [ ] Тест на iPhone (iOS 15+) и Android (API 28+)
- [ ] Проверка RTL (если нужен арабский, но для KZ не критично)
- [ ] Переводы на казахском проверены носителем
- [ ] Privacy Policy и Terms of Use (для App Store)

---

## 9. КОНТАКТЫ И РЕСУРСЫ

**Supabase Flutter Docs:** https://supabase.com/docs/reference/dart  
**Flutter Architecture Samples:** https://github.com/bizz84/architecture_samples  
**Riverpod Docs:** https://riverpod.dev/  

**Тестовые данные:**
- Customer: prosayat@gmail.com / Test123!
- Contractor: whoigitall@gmail.com / Test123!
- Supervisor: airproductkz@gmail.com / Test123!
- Admin: pupuzika2002@gmail.com / (2FA required)

---

*Этот документ является исчерпывающим ТЗ. Любые отклонения от архитектуры согласовывайте с техническим директором (Product Owner).*
```