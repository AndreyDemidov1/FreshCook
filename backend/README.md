# FreshCook — серверная часть (практики 8–11)

## Назначение и состояние

Сервер FreshCook обеспечивает регистрацию и вход через Supabase Auth, хранение данных в PostgreSQL, персональный CRUD через PostgREST с RLS и обращения к внешним каталогам через пять Supabase Edge Functions.

**Адрес развёрнутого проекта:** `https://jntfcdjepqsxyybxelrm.supabase.co`.

- Спецификация интерфейса: [`../openapi.yaml`](../openapi.yaml), версия контракта **0.3.0** (18 путей API).
- Миграция: `supabase/migrations/202611060001_initial_schema.sql` (14 прикладных таблиц и вспомогательная схема `internal`).
- Начальные данные: `supabase/seed.sql` (системные категории и базовые ингредиенты).
- Проверка схемы: `scripts/verify_schema.sql` (таблицы, RLS, стартовые категории).
- Коллекции Postman: [`postman/`](postman/).
- План и результаты тестирования: [`tests/TEST_PLAN.md`](tests/TEST_PLAN.md), [`../docs/11-server-testing.docx`](../docs/11-server-testing.docx).

### Архитектура

```text
Android (впоследствии)
  ├── Supabase Auth — вход и выдача JWT
  ├── PostgREST /rest/v1 — данные пользователя, RLS в PostgreSQL
  └── Edge Functions /functions/v1 — JWT, проверка параметров,
           лимит, кэш и обращения к Open Food Facts / TheMealDB
```

`apikey` — публичный ключ проекта, **не заменяет пользовательский JWT**. Клиент не получает секретных ключей или права администратора. Edge Functions используют серверный доступ к общему кэшу; личные данные остаются под контролем RLS.

### Таблицы

| Группа | Таблицы |
|---|---|
| Аккаунт | `profiles`, `user_settings` |
| Продукты и запасы | `product_categories`, `products`, `storage_zones`, `stock_batches`, `ingredients`, `product_ingredients` |
| Рецепты и планирование | `recipe_categories`, `recipes`, `recipe_ingredients`, `meal_plan_selections` |
| Покупки | `shopping_items` |
| Кэш | `catalog_query_cache` |

Пользователи Supabase хранятся отдельно в `auth.users`. Вспомогательная `internal.catalog_rate_windows` используется для лимита и не входит в 14 пользовательских таблиц.

### Endpoints

| Метод | Путь | Источник |
|---|---|---|
| GET | `/functions/v1/products-lookup?gtin=3017620422003` | Open Food Facts |
| GET | `/functions/v1/recipes-search?query=chicken` | TheMealDB |
| GET | `/functions/v1/recipe-details?id=52772` | TheMealDB |
| GET | `/functions/v1/recipes-by-ingredient?ingredient=chicken_breast` | TheMealDB |
| GET | `/functions/v1/recipe-categories` | TheMealDB |
| GET/POST/PATCH/DELETE | `/rest/v1/{table}` (в рамках разрешённых методов) | PostgREST + RLS |

Это **пять Edge Functions**. Шестой пример практики 8 — `POST /rest/v1/shopping_items` — относится к существующему PostgREST, а не новой функции.

Результат внешнего каталога нормализуется в JSON. Отсутствующие количества не выдумываются: `measureText` остаётся исходным текстом TheMealDB, `quantity`/`unit` могут быть `null`. Срок годности пользователь вводит для собственной партии, а не извлекает из GTIN.

Кэш общих запросов хранится в `catalog_query_cache` (время и срок действия), приватные запасы в него не попадают. Проектное ограничение — 30 запросов в минуту на пользователя; превышение должно возвращать `429 RATE_LIMITED`. Таймаут провайдера — 6,5 с. Собственные ошибки Edge Functions: `error.code`, `error.message`, `error.requestId`. Ошибки PostgREST/Auth имеют собственный формат.

## Локальный запуск

Требования: Docker Desktop, Supabase CLI, доступ к интернету для загрузки образов и внешних каталогов. Команды выполнять **из папки `backend/`**.

```bash
supabase start
supabase db reset --local
supabase status
```

После запуска `supabase status` показывает адрес API/Studio и локальный публичный ключ. В Studio → SQL Editor можно запустить `scripts/verify_schema.sql`: блок `DO` при успехе показывает `Success. No rows returned`.

Настройка переменных Edge Functions:

```bash
cp supabase/functions/.env.example supabase/functions/.env
```

В `.env` укажи действительный контакт Open Food Facts (`OFF_USER_AGENT`) и разрешённый API-ключ TheMealDB (`THEMEALDB_API_KEY`; публичное тестовое значение `1` подходит только для учебной разработки).

```bash
supabase functions serve --no-verify-jwt --env-file supabase/functions/.env
```

`--no-verify-jwt` отключает только проверку шлюза; внутри функций пользовательский JWT проверяется через Supabase Auth. Сам `.env` **не добавляется в Git**.

Остановить функции: `Ctrl+C`; остановить локальный Supabase: `supabase stop`.

## Развёртывание в облако

```bash
supabase login
supabase link --project-ref jntfcdjepqsxyybxelrm
supabase secrets set --env-file supabase/functions/.env
supabase functions deploy products-lookup --no-verify-jwt
supabase functions deploy recipes-search --no-verify-jwt
supabase functions deploy recipe-details --no-verify-jwt
supabase functions deploy recipes-by-ingredient --no-verify-jwt
supabase functions deploy recipe-categories --no-verify-jwt
supabase functions list
```

Перед новой отправкой миграций проверь `supabase migration list --remote`: имя SQL-файла должно соответствовать зарегистрированной версии миграции. Миграция базы уже применена в проекте; не запускай `supabase db reset --linked` для работающего облачного экземпляра. `supabase db push --remote` нужен только для **новых** миграций, после проверки их содержимого.

Для отправки HTTP-запроса необходимы заголовки:

```http
apikey: <SUPABASE_PUBLISHABLE_KEY>
Authorization: Bearer <USER_ACCESS_TOKEN>
```

Тестовые пользователи A и B должны быть предварительно созданы/подтверждены в нужном экземпляре Supabase. Реальные пароли, JWT, private/admin keys и `.env` в репозитории не хранятся.

## Тестирование (практика 11)

### Unit-тесты без внешних сервисов

51 тест на встроенном тестовом фреймворке Node.js 22 (без пакетов npm):

```bash
# Из корня FreshCook (не из backend)
node --disable-warning=ExperimentalWarning --experimental-strip-types --test backend/tests/unit/*.test.mjs
```

Если Node.js не установлен, можно использовать Docker Desktop из корня репозитория:

```bash
docker run --rm -v "$(pwd):/workspace" -w /workspace node:22 \
  node --disable-warning=ExperimentalWarning --experimental-strip-types --test backend/tests/unit/catalog.test.mjs backend/tests/unit/contract.test.mjs
```

Запуск использует сам `backend/supabase/functions/_shared/catalog.ts`; сеть не требуется. Проверяются валидаторы, трансформация ответов, кэш, ошибки провайдера, лимиты и валидность Postman-коллекции.

### Интеграционные тесты Postman

Коллекции практик 9–11 и единый шаблон окружения находятся в [`postman/`](postman/). Порядок запуска, шесть необходимых переменных, структура 43 проверочных запросов и очистка тестовых данных описаны в **[`postman/README.md`](postman/README.md)**. Для повторяемого запуска нужны две заранее созданные подтверждённые тестовые учётные записи; пароли и JWT не хранятся в репозитории.

### GitHub Actions

`.github/workflows/backend-tests.yml`:

- `push` / `pull_request`: **автоматически** запускаются все 51 unit/contract-теста;
- `workflow_dispatch`: дополнительно запускается **Newman/Postman** против облачного Supabase, если предварительно заданы переменная и секреты репозитория.

Настройка в GitHub → Settings → Secrets and variables → Actions:

| Тип | Название | Пример / назначение |
|---|---|---|
| Variable | `FRESHCOOK_BASE_URL` | `https://jntfcdjepqsxyybxelrm.supabase.co` |
| Secret | `FRESHCOOK_PUBLISHABLE_KEY` | Публичный ключ соответствующего проекта |
| Secret | `FRESHCOOK_TEST_EMAIL_A`, `FRESHCOOK_TEST_PASSWORD_A` | Подтверждённый тестовый аккаунт A |
| Secret | `FRESHCOOK_TEST_EMAIL_B`, `FRESHCOOK_TEST_PASSWORD_B` | Подтверждённый тестовый аккаунт B |

После заполнения запускай `Actions → FreshCook backend tests → Run workflow`. Отчёт `newman.xml` выгружается в артефакты запуска. **До реального запуска на GitHub успешность этого задания подтверждается только для unit-тестов, а не для облачных тестов Newman.**

## Безопасность и ограничения

- `.env`, пароли и JWT — только локально либо в GitHub Secrets; ни один service-role/admin key не нужен клиенту.
- В локальной среде `supabase db reset --local` уничтожает **локальные** тестовые данные. Не выполнять для облачной БД.
- Регистрировать пользователей и настраивать SMTP для реальных email-сценариев — отдельные операции; учебные подтверждённые пользователи не проверяют SMTP-доставку.
- Бесплатный TheMealDB фильтрует только по **одному** ингредиенту. Нормализация единиц, пересчёт порций, офлайн-кэш Android и интеллектуальные замены — задачи мобильного этапа, не считаются реализованными сервером.
- Итоговая контрольная точка этапа: после слияния Pull Request и проверки тестов создать Git-тег `v0.3-backend`.
