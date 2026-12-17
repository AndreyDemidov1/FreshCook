# FreshCook — продукты, рецепты и покупки

[![Android CI](https://github.com/AndreyDemidov1/FreshCook/actions/workflows/mobile.yml/badge.svg)](https://github.com/AndreyDemidov1/FreshCook/actions/workflows/mobile.yml) [![Domain coverage](https://img.shields.io/badge/Domain_coverage-89.86%25-brightgreen)](docs/kover/domain/) [![ViewModel coverage](https://img.shields.io/badge/ViewModel_coverage-76.55%25-brightgreen)](docs/kover/coverage-summary.txt)

FreshCook — Android-приложение для учёта домашних продуктов, контроля сроков годности и планирования покупок на основе рецептов. Главная цель — использовать имеющиеся запасы и покупать только недостающие ингредиенты.

## Скачать

[APK версии 1.0](https://github.com/AndreyDemidov1/FreshCook/releases/download/v1.0/FreshCook-1.0.apk) · [GitHub Releases](https://github.com/AndreyDemidov1/FreshCook/releases)

<img src="docs/release-qr.png" width="150" alt="QR-код скачивания APK" />

Ссылка на APK станет доступна после публикации релиза. Android 7.0 (API 24) и выше. При установке APK разрешите установку из выбранного источника. Для проверки используйте чистый эмулятор или отдельное устройство: релизная подпись отличается от отладочной.

## Возможности

- Учёт продуктов, партий, категорий, мест хранения и сроков годности; календарь и уведомления.
- Сканирование штрихкода, ручной ввод, фото через камеру и галерею.
- Поиск рецептов, собственные рецепты, план блюд, изменение порций.
- Расчёт недостающих ингредиентов для нескольких рецептов; ручные и рассчитанные покупки.
- Локальное хранение и кэш, обработка отсутствия сети, повторные запросы.
- Регистрация, вход, подтверждение email и восстановление пароля через Supabase.
- Светлая и тёмная темы, адаптация под смартфоны и планшеты.

Срок годности партии вводится пользователем, если его нет в исходных данных. Облачная синхронизация запасов между устройствами не реализована; экран синхронизации отображает состояние локальных данных. Новые внешние карточки требуют сети.

## Скриншоты приложения

<img src="docs/adaptive-ui/phone-portrait.png" width="220" alt="Смартфон" />
<img src="docs/adaptive-ui/phone-landscape.png" width="460" alt="Альбомная ориентация" />

<img src="docs/adaptive-ui/tablet.png" width="640" alt="Планшет" />

## Архитектура и технологии

Kotlin, Jetpack Compose, MVVM, Clean Architecture, Hilt, Room, DataStore, Coroutines/Flow, Retrofit/OkHttp, Kotlin Serialization, CameraX, ML Kit, WorkManager, Coil. Backend: Supabase Auth, PostgreSQL/RLS, Edge Functions, Open Food Facts и TheMealDB.

`presentation → domain ← data`: ViewModel вызывает UseCase; доменный слой не зависит от Android; адаптеры и репозитории реализуют доменные интерфейсы. Hilt связывает реализации, мапперы отделяют DTO/Entity от доменных моделей.

## Запуск из исходников

1. Открыть `mobile/` в Android Studio. Требуются JDK 25, Android SDK 37.0 и Build Tools 36.0.0.
2. В локальном `mobile/local.properties` указать `freshcook.supabase.url` и `freshcook.supabase.publishableKey` (публичный клиентский ключ Supabase). Не добавлять service_role или серверные секреты.
3. Выполнить Gradle Sync и запустить `app` на эмуляторе или устройстве.

```powershell
cd mobile
.\gradlew.bat spotlessCheck :domain:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Инструментальные тесты запускать только на тестовом эмуляторе. Отчёты Kover: [Domain](docs/kover/domain/), [App](docs/kover/app/), [методика](docs/kover/coverage-summary.txt). Покрытие строк Domain — 89,86%; логики ViewModel — 76,55% (не всего Presentation). По итогам локальных проверок этапа тестирования — 258 тестов: 78 Domain, 109 App, 71 инструментальный. Бейджи покрытия отражают сохранённый отчёт, а не динамический расчёт CI.

## Релиз

Версия приложения 1.0, versionCode 1. R8 включён для release. Для подписанной сборки задать `FRESHCOOK_RELEASE_KEYSTORE` (путь к PKCS12), `FRESHCOOK_RELEASE_PASSWORD`; alias `freshcook`, один пароль хранилища и ключа. Запустить `:app:assembleRelease`. Для автоматической публикации по тегу `v1.0` настроить GitHub Actions Secrets: `FRESHCOOK_RELEASE_KEYSTORE_BASE64`, `FRESHCOOK_RELEASE_PASSWORD`, `FRESHCOOK_SUPABASE_URL`, `FRESHCOOK_SUPABASE_PUBLISHABLE_KEY`. Хранилище ключей и пароли не коммитить. История изменений: [CHANGELOG.md](CHANGELOG.md).

## Документация

| Этап | Материалы |
|---|---|
| Идея и требования | [Идея](docs/01-idea.docx), [ТЗ](docs/02-tz.docx), [стек](docs/03-stack.docx) |
| Архитектура и дизайн | [Архитектура](docs/04-architecture.docx), [дизайн-система](docs/05-design-system.docx), [Figma](https://www.figma.com/design/WMzioH3zSCi3AyU6xFi2Ua/DesignForFreshCook), [диаграммы](docs/diagrams/) |
| Backend | [Реализация](docs/08-backend.docx), [OpenAPI](openapi.yaml), [тестирование](docs/11-server-testing.docx) |
| MVP | [Ревью](docs/24-mvp-review.docx), [описание защиты](docs/24-mvp-defense.docx) |
| Тестирование | [Тест-план](docs/25-app-testing.docx), [Kover](docs/kover/) |
| Итог | [Отчёт](docs/report.pdf), [презентация](docs/presentation.pdf) |

Структура: `mobile/app` — Android-клиент, `mobile/domain` — чистый Kotlin, `backend` — Supabase и серверные тесты, `docs` — документация, `.github/workflows` — CI.
