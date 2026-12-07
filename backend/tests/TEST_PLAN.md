# План тестирования сервера FreshCook (практика № 11)

## Объект и объём

- PostgreSQL / PostgREST: 13 персональных/справочных путей, авторизация через Supabase Auth, RLS.
- Пять Edge Functions: валидация, единые ошибки, интеграции Open Food Facts / TheMealDB, кэш, rate limiting.
- Контракт: `openapi.yaml`, версия 0.3.0; 18 путей API.
- Среды: локальная (`http://127.0.0.1:54321`) и облачная (`https://jntfcdjepqsxyybxelrm.supabase.co`).

## Критерии успешности

1. Не менее 10 unit-тестов прошли: реализован **51** тест с независимыми проверками.
2. Положительные запросы возвращают документированные статусы и JSON-поля.
3. Негативные обращения проверены **для каждого из 18 путей** (5 Edge + 13 PostgREST), не только для одного примера.
4. RLS не позволяет пользователю B читать, менять или удалять пользовательские строки A.
5. Нет публичных паролей, JWT, админских ключей в репозитории и выводе отчёта.
6. CI запускает unit-тесты на push/PR; интеграция через ручной запуск с GitHub Secrets.

## Тест-кейсы

| ID | Область | Предусловие и действие | Ожидаемый результат | Автоматизация |
|---|---|---|---|---|
| TC-01 | Auth | Подтверждённый A входит с верным паролем | 200, непустой JWT | Postman Setup |
| TC-02 | Auth | Подтверждённый B входит с верным паролем | 200, непустой JWT | Postman Setup |
| TC-03 | Profile | A и B читают профили | 200, по одной своей записи | Postman Setup |
| TC-04 | Products GET | Правильный GTIN Nutella | 200, корректный barcode/source | Postman Edge |
| TC-05 | Recipes search | Запрос chicken | 200, массив items | Postman Edge |
| TC-06 | Recipe details | ID 52772 | 200, ingredients[] и id | Postman Edge |
| TC-07 | Ingredient search | chicken_breast | 200, массив items | Postman Edge |
| TC-08 | Categories | GET категорий | 200, непустой items | Postman Edge |
| TC-09 | GTIN invalid | gtin=not-a-barcode | 400 VALIDATION_ERROR | Postman Neg. Edge |
| TC-10 | Search invalid | Пустой query | 400 VALIDATION_ERROR | Postman Neg. Edge |
| TC-11 | Recipe ID invalid | id=abc | 400 VALIDATION_ERROR | Postman Neg. Edge |
| TC-12 | Ingredient invalid | ingredient=<script> | 400 VALIDATION_ERROR | Postman Neg. Edge |
| TC-13 | Method | POST recipe-categories | 405 METHOD_NOT_ALLOWED | Postman Neg. Edge |
| TC-14 | Auth invalid | Неверный Bearer JWT | 401 UNAUTHORIZED | Postman Neg. Edge |
| TC-15 | REST validation | GET с отсутствующим полем на каждом из 13 путей | 400 + JSON с code | 13 Postman запросов |
| TC-16 | CRUD create | A создаёт собственный товар | 201, получен id | Postman RLS |
| TC-17 | CRUD read | A читает свой товар | 200, одна запись | Postman RLS |
| TC-18 | RLS read | B читает ID товара A | 200, [] | Postman RLS |
| TC-19 | RLS update | B меняет товар A | 200, [] — нет изменённых записей | Postman RLS |
| TC-20 | RLS delete | B удаляет товар A | 200, [] — нет удалённых записей | Postman RLS |
| TC-21 | RLS spoof | B создаёт товар от имени A | 400 или 403 | Postman RLS |
| TC-22 | CRUD update | A меняет свой товар | 200, изменённое поле | Postman RLS |
| TC-23 | CRUD delete | A удаляет товар и проверяет отсутствие | 200, затем [] | Postman RLS |
| TC-24 | Shopping | A создаёт покупку | 201, возвращён id | Postman Shopping |
| TC-25 | Shopping RLS | B читает покупку A | 200, [] | Postman Shopping |
| TC-26 | Shopping delete | A удаляет свою покупку | 200, удалена запись | Postman Shopping |
| TC-27 | Shopping validation | Создание без owner_id | 400 или 403 | Postman Shopping |
| TC-28 | Cache | Второй идентичный запрос | В кэше актуальная запись, провайдер не вызывается | Unit; вручную в облаке |
| TC-29 | Rate limit | Превышено 30 обращений в минуту | 429 RATE_LIMITED | Unit; отдельная нагрузочная проверка |
| TC-30 | API provider error | Источник возвращает 500 или некорректный JSON | 502, безопасный error | Unit |
| TC-31 | Config | Нет OFF_USER_AGENT/THEMEALDB_API_KEY | 500 CONFIGURATION_ERROR | Unit |
| TC-32 | CI | Push или Pull Request в GitHub | unit job зелёный | GitHub Actions |
| TC-33 | CI integration | Ручной запуск с шестью GitHub-переменными | Запуск Newman, артефакт junit | GitHub Actions |

## Автоматизация и воспроизводимость

Unit-тесты: `node --disable-warning=ExperimentalWarning --experimental-strip-types --test backend/tests/unit/*.test.mjs` из корня FreshCook. Прямое обращение к интернету и Supabase отсутствует; внешние ответы внедряются через `CatalogDeps`, что позволяет независимо проверять код преобразования и управления ошибками.

Интеграция: `backend/postman/FreshCook_Backend_Regression.postman_collection.json` и безопасный шаблон шести переменных из практики 9. Две подтверждённые тестовые учётные записи обязательны; новая регистрация не выполняется. В CI используется Newman; секреты задаются в настройках репозитория. Интеграционные проверки **не считаются пройденными**, пока Runner или GitHub Actions не завершится без падений.

## Риски и исключения

- Поставщики внешних API могут быть недоступны. Поэтому unit-тесты используют подменённые ответы; интеграционные тесты требуют сеть.
- Rate limiting — 30 вызовов/мин: при повторном быстром запуске некоторых Edge-запросов возможен ожидаемый 429. Повторить через минуту.
- Тестовые POST создают временные данные; cleanup выполняется в последующих запросах. При аварии проверить БД.
- Доставка email по SMTP и восстановление пароля не подтверждены этими тестами.
- Негативные REST-кейсы проверяют неверное поле выборки для каждого пути; отдельные RLS-сценарии дают более содержательную проверку изоляции между двумя аккаунтами.
