# Peshehod

Приложение для пеших маршрутов на Kotlin Multiplatform. Android и iOS используют общий интерфейс Compose и Supabase Auth. Локальные данные приложения остаются в Room.

Текущий порядок работ и схема хранения описаны в [PLAN.md](PLAN.md).

Макеты и общие правила интерфейса описаны в [design/DESIGN.md](design/DESIGN.md).

## Что нужно

- JDK 21;
- Android SDK 37.2 и Platform Tools с `adb`;
- для локальной разработки на Windows — Docker Desktop с WSL 2 и [Supabase CLI](https://github.com/supabase/cli/releases/tag/v3.6.0) 3.6.0 в PATH;
- Mac с Xcode 26.6 для местного запуска iOS. Для проверки через GitHub Actions Mac не нужен.

## Локальный запуск

1. Откройте Docker Desktop и дождитесь **Engine running**. Вручную запускать контейнеры не нужно.
2. [Подключите телефон](#телефон-по-usb-или-wi-fi) или запустите эмулятор.
3. В терминале Android Studio откройте PowerShell 7 в корне проекта и выполните

```powershell
.\start-local.ps1
adb reverse tcp:54324 tcp:54324
```

На телефоне откройте **«Пешеход Локально»** и в браузере [Mailpit](http://127.0.0.1:54324).
Скрипт подключает API (порт 54321), вторая команда — почту (порт 54324).

### Если телефон переподключился

Когда Supabase уже запущен, достаточно восстановить оба порта после подключения телефона.

```powershell
adb reverse tcp:54321 tcp:54321
adb reverse tcp:54324 tcp:54324
```

Если устройств несколько, возьмите идентификатор телефона из первой колонки `adb devices` и используйте
`adb -s <серийный_номер> reverse ...` в обеих командах.

### Остановка и перезапуск

Для остановки выполните `.\stop-local.ps1`. Данные сохранятся.
После правок [конфига](supabase/config.jsonc) или [писем](supabase/templates)
остановите сервер и повторите [локальный запуск](#локальный-запуск).
Чтобы отключить доступ телефона к почте, выполните `adb reverse --remove tcp:54324`.

### Настройка Windows

Если терминал не видит `supabase` или `adb`, добавьте недостающую папку в
**Переменные среды → Переменные пользователя → Path** и перезапустите Android Studio.

- `%LOCALAPPDATA%\Programs\Supabase`
- `%LOCALAPPDATA%\Android\Sdk\platform-tools`

### Локальные сервисы

При первом запуске CLI скачает образы Docker. Скрипт проверит сеть `peshehod-local`,
запустит Supabase и запишет открытый ключ в `supabase/.temp/publishable-key` вне Git.

| Сервис | Адрес на компьютере |
| --- | --- |
| API | `http://127.0.0.1:54321` |
| PostgreSQL | `127.0.0.1:54322` |
| [Studio](http://127.0.0.1:54323) | `http://127.0.0.1:54323` |
| [Mailpit](http://127.0.0.1:54324) | `http://127.0.0.1:54324` |

Для запуска используйте скрипт. При прямом вызове `supabase start` Docker Desktop 29
может открыть порты в домашней сети даже с настройкой `host_binding_ipv4`.
Скрипт собирает [LoopbackDocker.cs](supabase/LoopbackDocker.cs) штатным компилятором
.NET Framework в Windows. Только на время запуска CLI этот помощник добавляет
`127.0.0.1` к каждому публикуемому порту. Системные настройки Docker не меняются.
CLI 3.6.0 выводит общее предупреждение о `0.0.0.0`. Скрипт проверяет привязки
через `docker ps` и останавливает проект, если видит открытый наружу порт.

### Телефон по USB или Wi-Fi

Для USB включите отладку по USB, подключите телефон и разрешите отладку с этого компьютера.
Проверьте через `adb devices`, что рядом с телефоном стоит `device`.

Для Wi-Fi включите беспроводную отладку. Для первого сопряжения выберите в Android Studio
**Pair Devices Using Wi-Fi** или выполните `adb pair IP:порт_сопряжения` и введите код.
Если телефон не появился в `adb devices`, передайте скрипту адрес и порт подключения
с основного экрана беспроводной отладки. Замените данные в примере своими.

```powershell
.\start-local.ps1 -Phone 192.168.1.10:37541
adb reverse tcp:54324 tcp:54324
```

### Варианты Android

В Android Studio откройте **Build Variants** и выберите вариант модуля `androidApp`.

Адреса и открытые ключи заданы в [gradle.properties](gradle.properties).

| Вариант | Сервер | Адрес | Открытый ключ | Суффикс приложения |
| --- | --- | --- | --- | --- |
| `local` | Supabase на компьютере через ADB | `LOCAL_API_URL` | Файл `supabase/.temp/publishable-key` от `start-local.ps1` | `.local` |
| `debug` | Supabase Free | `DEBUG_API_URL` | `DEBUG_API_KEY` | `.debug` |
| `release` | Свой сервер с HTTPS | `RELEASE_API_URL` | `RELEASE_API_KEY` | Без суффикса |

«Пешеход Локально» и «Пешеход» можно установить вместе. У каждой версии свои данные
и сеанс входа. Приложение разрешает HTTP только в `local` для `127.0.0.1`.

Gradle передаёт адрес и ключ выбранного варианта в `BuildConfig.API_URL` и `BuildConfig.API_KEY`.
iOS использует те же адрес и ключ Supabase Free, что и Android `debug`.
Для `release` задайте `RELEASE_API_URL` и `RELEASE_API_KEY` в `~/.gradle/gradle.properties`
или передайте через `-P` в CI. Без этих значений сборка выпуска остановится. Клиент принимает только открытые
ключи `sb_publishable_…`. Не передавайте ему пароли БД, `service_role` и `sb_secret_…`.

Все варианты Android используют один `GOOGLE_WEB_CLIENT_ID`. Для входа через Google
зарегистрируйте в Google Cloud каждую пару имени пакета и SHA-1 сертификата подписи
и включите Google на нужном сервере Supabase. Локальный Supabase читает из файла `.env`
в корне проекта список `SUPABASE_AUTH_EXTERNAL_GOOGLE_CLIENT_ID` (через запятую, первым идёт
веб-клиент) и секрет веб-клиента `SUPABASE_AUTH_EXTERNAL_GOOGLE_CLIENT_SECRET`.

### Вход по ссылке на Android `local`

Сначала [запустите Supabase и подключите Mailpit](#локальный-запуск).

#### Что нужно приложению

- Адрес API — `http://127.0.0.1:54321`. Открытый ключ `sb_publishable_…` берите
  из `supabase/.temp/publishable-key` после запуска. Для `local` нужен доступ по HTTP к `127.0.0.1`.
- В Auth задайте `flowType = FlowType.PKCE`, `scheme = "ru.pavlig43.peshehod.local"`,
  `host = "auth"`. Для регистрации и входа вызывайте
  `signInWith(OTP, redirectUrl = "ru.pavlig43.peshehod.local://auth")`
  с полями `email` и `createUser = true`.
- В Android нужен фильтр ссылок для этой схемы и хоста с действием `VIEW` и категориями
  `DEFAULT` и `BROWSABLE`. Передавайте входящий Intent в `supabase.handleDeeplinks(intent)`
  при запуске и в `onNewIntent`, если приложение уже открыто.

В [схеме CLI 3.6.0](https://github.com/supabase/cli/blob/v3.6.0/apps/cli/schemas/config/v1.json)
`api.external_url` задаёт адрес API. Кнопка в письме использует
[`{{ .ConfirmationURL }}`](https://supabase.com/docs/guides/auth/auth-email-templates)
и ведёт на `http://127.0.0.1:54321/auth/v1/verify`. После проверки Auth возвращает
пользователя на `ru.pavlig43.peshehod.local://auth?code=…`. Адрес без параметров
задан как [адрес возврата](https://supabase.com/docs/guides/auth/redirect-urls)
по умолчанию в `auth.site_url` и явно разрешён в `auth.additional_redirect_urls`.
[Kotlin SDK](https://supabase.com/docs/reference/kotlin/initializing) должен обменять
код на сеанс с помощью секрета PKCE, который сохранил при запросе ссылки.

#### Как проверить вход

1. В «Пешеход Локально» запросите ссылку для нового адреса. До перехода по ссылке
   сеанса быть не должно. В Mailpit на том же телефоне откройте письмо
   «Пешеход — подтверждение почты» (`confirmation`). Для ещё не подтверждённого
   адреса тоже используется этот шаблон.
2. Проверьте русский и английский тексты. Нажмите «Войти в Пешеход».
   Ожидается возврат в приложение с активным сеансом без пароля и ввода кода.
   В Studio на компьютере в **Authentication → Users** проверьте, что почта подтверждена.
3. Выйдите из аккаунта. Спустя минуту после первого запроса введите тот же адрес.
   Ожидается письмо «Пешеход — ссылка для входа» (`magic_link`).
   Нажмите ту же кнопку и проверьте вход в тот же аккаунт.
4. Для проверки лимита выйдите, подождите минуту и запросите ссылку на тот же
   подтверждённый адрес. Не открывая письмо, повторите запрос раньше чем через
   60 секунд. Новое письмо не должно прийти. Если запрос дошёл до Auth, ожидается
   HTTP 429. Таймер кнопки сам по себе не проверяет сервер. Через 60 секунд
   после последней отправки запросите ссылку снова и откройте только последнее письмо.
   Новый запрос может заменить секрет PKCE для старой ссылки.

Общий лимит Auth — 100 писем в час. Письма остаются в Mailpit на компьютере.
В конфиге явно указан внутренний SMTP Mailpit, чтобы CLI применил лимит.
Значения `mailpit` в полях логина и пароля — заглушки для локальной почты.

### Сборка и остановка

```powershell
.\gradlew.bat checkLocalization :androidApp:assembleLocal :androidApp:assembleDebug
.\stop-local.ps1
```

## Автотесты входа

В Android Studio выберите конфигурацию из таблицы и нажмите ▶. Те же задачи можно запустить из корня проекта в PowerShell.

| Конфигурация | Команда | Сценарии |
|---|---|---|
| Auth Tests | `.\gradlew.bat authTests` | 30 основных проверок, включая Android |
| Auth Social Tests | `.\gradlew.bat authSocialTests` | 8 проверок с настоящими аккаунтами Google и VK |
| Auth All Tests | `.\gradlew.bat authAllTests` | Все 38 проверок |

Для Windows нужны запущенный Docker Desktop, настроенный [локальный Supabase](#локальный-запуск), Python 3.12, PowerShell 7, Android CLI, `adb` и эмулятор `Pixel_9`. Команды `python`, `pwsh`, `android`, `adb`, `docker` и `supabase` должны быть в PATH. Если Deno нет в PATH, при первом запуске основных тестов скрипт скачает Deno 2.9.10 для Windows x64 в `build/auth-tests` и проверит SHA-512.

Gradle запускает локальный Supabase и Pixel 9, если они остановлены, собирает и ставит вариант `local` и тестовый APK. Тесты работают только с `Pixel_9`. Не запускайте две конфигурации одновременно. Пока идут тесты, оставьте эмулятор свободным.

Если в «Пешеход Локально» уже есть сеанс, проверки на эмуляторе получат статус «заблокирован». Для Google и VK нужен интернет и подключённый тестовый аккаунт. Тесты не вводят пароли и коды. Записи настоящих аккаунтов в Supabase сохраняются. Проверки почты и серверного входа VK удаляют только свои временные данные.

Один полный прогон почтовых тестов отправляет 22 письма. [Локальный лимит](supabase/config.jsonc) — 100 писем в час на весь проект. Если Auth вернул `over_email_send_rate_limit`, дождитесь обновления квоты.

Результат последнего запуска — [таблица по сценариям](build/reports/auth/results.md) и [JUnit XML](build/reports/auth/TEST-Auth.xml). Если хотя бы один выбранный тест упал, заблокирован или не запустился, Gradle завершает задачу с ошибкой. Вне выбранной группы будет отметка «не запускался».

Для проверки сессии и навигации без сервера и эмулятора выполните

```powershell
.\gradlew.bat :data:network:testAndroidHostTest :composeApp:testAndroidHostTest :feature:main:testAndroidHostTest
```

## Проверка версий зависимостей

Windows:

```powershell
.\gradlew.bat dependencyUpdates --no-configuration-cache --console=plain
```

Linux/macOS:

```sh
./gradlew dependencyUpdates --no-configuration-cache --console=plain
```

[Gradle Versions Plugin](https://github.com/ben-manes/gradle-versions-plugin)
проверяет корневую сборку и её модули. Задача не меняет версии зависимостей и Wrapper.
Предварительные выпуски не попадают в список обновлений, даже если текущая версия
уже содержит alpha, beta или RC.

Отчёты сохраняются в `build/dependencyUpdates/report.txt` и
`build/dependencyUpdates/report.json`. Каталог `build/` исключён из Git.
Новая версия в отчёте ещё не означает, что её можно принять без проверки.
Добавляйте `--refresh-dependencies` лишь при подозрении на устаревший кеш.

`datetime` остаётся на `0.8.0`: вариант `0.8.0-0.6.x-compat` нужен для старого API,
это не новая версия библиотеки.

Для проверки кода через Detekt и Compose Rules выполните

```powershell
.\gradlew.bat detektAll --no-configuration-cache --console=plain
```

На Linux/macOS замените `.\gradlew.bat` на `./gradlew`. Общий список замечаний —
`build/reports/detekt/detektAll.txt`; отчёты HTML, Markdown, SARIF и Checkstyle —
в `androidApp/build/reports/detekt/` и `composeApp/build/reports/detekt/`.
`detektAll` сначала запускает `detektAutoFix`, затем проверяет Kotlin-код всех
платформ и файлы сборки модулей. Оба шага пропускают тесты. Отдельные задачи
компиляций добавляют анализ типов. Повторные проверки тех же исходников
по наборам `SourceSet` отключены.

Для отдельной проверки компонентов Decompose и фабрик Metro выполните
`.\gradlew.bat detektArchitecture`. Она входит в `check` и `detektAll`.
При нарушении правил архитектуры `detektAll` записывает общий отчёт и завершается
с ошибкой. Остальные замечания Detekt не прерывают сборку. Команда
`detektAutoFix` не исправляет нарушения архитектуры. Список правил есть в
[`AGENTS.md`](AGENTS.md#проверка-архитектуры-через-detekt).

## Миграции Supabase

Таблицы, функции, права и политики RLS добавляйте через SQL в `supabase/migrations`.
CLI 3.6.0 создаст каталог вместе с первой миграцией. Пример

```powershell
supabase migration new add_routes
# Заполните созданный SQL-файл перед применением.
supabase migration up
```

Проверьте доступ без входа, под владельцем и под другим пользователем.
Для Free проверьте целевой проект и список изменений через
`supabase db push --remote=<project-ref> --dry-run`, затем примените те же файлы
без `--dry-run`. На своём сервере используйте тот же набор миграций по порядку.
Настройки Auth и шаблоны `supabase/templates` переносите отдельно от SQL.

## iOS

Минимальная версия iOS — 15.5. На Mac с Apple Silicon откройте
`iosApp/iosApp.xcodeproj`, выберите схему `iosApp` и симулятор iPhone.
Перед компиляцией Swift Xcode собирает статический `Shared.framework` из `:composeApp`.

Для входа по ссылке из письма откройте в проекте Supabase Free
**Authentication → URL Configuration → [Redirect URLs](https://supabase.com/docs/guides/auth/redirect-urls)**.
Добавьте `ru.pavlig43.peshehod://auth`, если адреса ещё нет в списке.
Откройте письмо на том же iPhone, где запросили ссылку. Приложение передаст ссылку
в Supabase SDK, который обменяет код на сеанс.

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
