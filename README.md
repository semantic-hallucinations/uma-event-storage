# Event Storage Service 

Сервис для хранения истории чатов, событий и аналитики для интеллектуального ассистента университета.

## 🚀 Запуск локально

Копируем env:

```
cp .env.example .env
```

Запускаем компоуз:

```
docker-compose up --build
```

## API Эндпоинты

Базовый путь: `/api/events/telegram`

### 1. Сохранение событий

Используется клиентами (Telegram-бот, n8n, Web) для логирования действий.

* **POST** `/api/events/telegram`
* *Body:* `NewTelegramEventDto` (см. Формат данных)
* *Response:* `201 Created`


### 2. Контекст для RAG / LLM

Получение истории переписки для формирования промпта. Возвращает список сообщений в хронологическом порядке (от старых к новым).

* **GET** `/api/events/telegram/context/{telegramUserId}`
* *Params:* `limit` (int, default=10) — глубина контекста.
* *Example:* `GET /api/events/context/123456?limit=20`


### 3. История и Администрирование

Получение полной истории событий пользователя с пагинацией (от новых к старым).

* **GET** `/api/events/telegram/history/{telegramUserId}`
* *Params:* `page` (int, def=0), `size` (int, def=20)


### 4. Аналитика и Поиск

* **GET** `/api/events/telegram/search` — Поиск по ключевым словам (`?userId=...&keyword=...`).
* **GET** `/api/events/telegram/exists/{telegramUserId}` — Проверка, является ли пользователь новым (true/false).
* **GET** `/api/events/telegram/stats/{telegramUserId}/count` — Кол-во сообщений с определенной даты (`?since=2023-10-01T00:00:00`).

---

## 💾 Формат данных

Сервис принимает JSON-запросы. Регистр значений в полях `initiator` и `type` не важен (можно `MESSAGE` или `message`).

### Обязательные поля

Пример минимального запроса:

```json
{
  "telegramUserId": 123456789,
  "initiator": "user",
  "type": "message"
}

```

### Полный запрос

Со всеми опциональными полями:

```json
{
  "telegramUserId": 123456789,
  "initiator": "user",
  "type": "message",
  "content": "Напиши мне диплом срочно!!! у меня 3 часа до сдачи",
  "metaData": {
    "tokens_used": 150,
    "rag_sources": ["doc_1", "doc_5"],
    "processing_time_ms": 450
  }
}
```
Мета дата может иметь любые поля в целом, это просто BSON
Это для аналитической инфы от n8n rag если захотим

### Справочники (Enums)

**Possible Initiators (`initiator`):**

* `USER` — Пользователь.
* `ASSISTANT` — RAG-пайплайн/оркестратор

**Possible Event Types (`type`):**

* `MESSAGE` — Обычное текстовое сообщение.
* `COMMAND` — Команда боту (например, `/start`, `/help`).
* `ERROR` — Сообщение об ошибке.

---

