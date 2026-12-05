# Peshehod

Kotlin Multiplatform-приложение для пеших маршрутов. Android запускает общий Compose UI; iOS подключает тот же `Shared` framework. Сервер — отдельная Spring Boot-сборка.

Текущий порядок работ и схема хранения описаны в [PLAN.md](PLAN.md).

Макеты и общие правила интерфейса описаны в [design/DESIGN.md](design/DESIGN.md).

## Что нужно

- JDK 21;
- Android SDK 37;
- Docker для PostgreSQL;
- Mac с Xcode 26.4 для iOS.

## Клиент

```powershell
.\gradlew.bat clean check :androidApp:assembleDebug
```

Debug-клиент Android обращается к `http://10.0.2.2:8080`.

## Проверка версий зависимостей

Windows:

```powershell
.\gradlew.bat dependencyUpdates --no-configuration-cache --console=plain
```

Linux/macOS:

```sh
./gradlew dependencyUpdates --no-configuration-cache --console=plain
```

[Gradle Versions Plugin 0.66.0](https://github.com/ben-manes/gradle-versions-plugin/blob/v0.66.0/README.md)
проверяет корневую сборку и её модули (`androidApp`, `shared`). Сервер — отдельная
сборка, эта команда его не проверяет. Задача не меняет версии зависимостей и Wrapper;
предварительные выпуски не попадают в список обновлений, даже если текущая версия
уже содержит alpha, beta или RC.

Отчёты сохраняются в `build/dependencyUpdates/report.txt` и
`build/dependencyUpdates/report.json`. Каталог `build/` исключён из Git.
Новая версия в отчёте ещё не означает, что её можно принять без проверки.
Добавляйте `--refresh-dependencies` лишь при подозрении на устаревший кеш.

`datetime` остаётся на `0.8.0`: вариант `0.8.0-0.6.x-compat` нужен для старого API,
это не новая версия библиотеки.

Проверка кода работает на Detekt `2.0.0-alpha.6` и Compose Rules `0.6.8`:

```powershell
.\gradlew.bat detektAll --no-configuration-cache --console=plain
```

На Linux/macOS замените `.\gradlew.bat` на `./gradlew`. Общий список замечаний —
`build/reports/detekt/detektAll.txt`; отчёты HTML, Markdown, SARIF и Checkstyle —
в `androidApp/build/reports/detekt/` и `shared/build/reports/detekt/`.
Проверка охватывает Kotlin-исходники всех платформ, тесты и файлы сборки модулей;
отдельные задачи компиляций добавляют анализ типов. Повторные проверки тех же
исходников по наборам `SourceSet` отключены. Замечания не прерывают сборку
(`ignoreFailures = true`) и не меняют код. Исправления запускаются только явной
командой `detektAutoFix`. Старый набор правил Decompose удалён: он требует API
Detekt 1. Настройки используют правила Detekt 2 по умолчанию и прежние исключения
проекта вместо полной копии старого конфига.

## Сервер

```powershell
docker compose up -d
Set-Location server
.\gradlew.bat test
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

Проверка после запуска: `GET http://localhost:8080/actuator/health`.

## iOS

Откройте `iosApp/iosApp.xcodeproj` на Mac. Цели `iosArm64` и `iosSimulatorArm64` требуют Xcode; на Windows они не собираются.

Минимальная версия iOS — `15.5`. MapLibre Compose `0.20.0` подключает свой движок;
старый Swift Package MapLibre удалён, нужные системные библиотеки заданы в `OTHER_LDFLAGS`.
Корневая навигация работает через Decompose на Android и iOS.
