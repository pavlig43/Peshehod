# Peshehod

Kotlin Multiplatform-приложение для пеших маршрутов. Android запускает общий Compose UI; iOS подключает тот же `Shared` framework. Сервер — отдельная Spring Boot-сборка.

Текущий порядок работ и схема хранения описаны в [PLAN.md](PLAN.md).

Макеты и общие правила интерфейса описаны в [design/DESIGN.md](design/DESIGN.md).

## Что нужно

- JDK 21;
- Android SDK 37;
- Docker для PostgreSQL;
- Mac с Xcode 26.6 для местного запуска iOS. Для проверки через GitHub Actions Mac не нужен.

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

Минимальная версия iOS — 15.5. На Mac с Apple Silicon откройте
`iosApp/iosApp.xcodeproj`, выберите схему `iosApp` и симулятор iPhone.
Перед компиляцией Swift Xcode собирает статический `Shared.framework` из `:composeApp`.
Вход по почте, регистрация и сброс пароля используют общий код Supabase.
На iOS кнопка Google пока недоступна. Вход через VK ещё не подключён.

### Проверка без Mac

После добавления [ios.yml](.github/workflows/ios.yml) в основную ветку проверку
можно [запустить вручную](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow)
с правом записи в репозиторий.

1. Откройте [Actions → iOS](https://github.com/pavlig43/Peshehod/actions/workflows/ios.yml).
2. Нажмите **Run workflow**, выберите ветку и подтвердите запуск.
3. В завершённом запуске скачайте **Artifacts → ios-results**. Внутри — журнал
   сборки `build.log`, журнал тестов `tests.log`, снимки экранов и `Launch.xcresult`
   для Xcode. Если сборка прервалась, сохраняются доступные файлы.

На `macos-26` с Apple Silicon, Xcode 26.6 и JDK 21 проверка компилирует Kotlin
для устройства и симулятора. Затем Xcode собирает приложение без сертификата.
UI-тесты запускают его на русском и английском, проверяют форму входа,
кнопки Google и VK и переход в гостевой режим. Учётная запись не нужна.

На Windows можно проверить компиляцию Kotlin без сборки и запуска приложения в Xcode.

```powershell
.\gradlew.bat :composeApp:compileKotlinIosArm64 :composeApp:compileKotlinIosSimulatorArm64
```
