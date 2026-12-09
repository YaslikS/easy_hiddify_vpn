# Правила работы с проектом

## 1. Язык общения

- Communicate with the user and write reports in Russian.
- Use English in project files, including code comments, log messages, and exception messages. Russian text belongs only in localized string resources.

## 2. Точечное чтение и проверка изменений

- Читать только те участки файлов, которые относятся к задаче. Не выгружать в контекст огромные логи, дампы или сгенерированные файлы: lock-файлы, build-директории, `.git`, `venv`, `.gradle`.
- Никогда не запускать `find`, `tree`, `ls -R` или рекурсивный `grep` по всему репозиторию без крайней необходимости.
- Если в запросе не указаны пути к файлам, сначала запросить их у пользователя или изучить только структуру корневого каталога (`ls -la`).
- Никогда не запускать полную сборку (`./gradlew build` или `assembleRelease`) для проверки мелких правок: это долго и расходует лимиты.
- Для проверки компиляции использовать быстрые таргеты: `./gradlew compileDebugKotlin`. Для точечной проверки тестов использовать `./gradlew testDebugUnitTest --tests "com.example.TargetTest"`.

## 3. Безопасность и границы рабочей области

- Категорически запрещается просматривать, читать, искать или изменять файлы и папки за пределами корневой директории текущего проекта без предварительного явного разрешения пользователя.
- Не выполнять неочевидных или выходящих за рамки прямого запроса действий без уточнения у пользователя.
- Категорически запрещается добавлять хардкод локализации, включая выдуманные языковые ключи и поля вроде `*_kk`, `*_kz` и подобных, которых нет в серверных DTO, а также обращаться к полям, отсутствующим в DTO или контрактах API, без прямого указания пользователя.

## 4. Код-стайл и правила вёрстки компонентов

### Форматирование и именованные аргументы в Kotlin

- Если в объявлении или вызове функции, конструктора или класса больше одного параметра или поля, всегда писать их в столбик: каждый параметр или поле на новой строке.
- При вызове функций и конструкторов в Kotlin всегда использовать именованные параметры (`paramName = value`).

### Запрет на лишние одноразовые переменные и перекладывание констант

- Категорически запрещается создавать локальные переменные, которые используются только один раз отдельно от вёрстки, например: `val isNameError = ...`, `val isSaveEnabled = ...`, `val isSelected = ...`, `val showCustomField = ...`, `val borderColor = ...`, `val height = 50.dp`, `val shape = Rounded8`.
- Все одноразовые выражения, флаги и вычисления, включая обёрнутые в `remember(...)`, необходимо подставлять напрямую в параметры UI-компонентов на месте их вызова.

### Строковые ресурсы вместо хардкода

- Все дефолтные пользовательские тексты и подсказки в компонентах брать из строковых ресурсов (`res/values/strings.xml` и `res/values-ru/strings.xml`), а не хардкодить строковыми литералами.
- Например, для `BaseSearchBar` использовать `placeholder: String = stringResource(R.string.search)`.

### Геттеры `*NotNull` в DTO и стабильность ключей Compose

- Каждый DTO хранить в отдельном файле с именем типа в пакете `data` соответствующего модуля. Не объявлять DTO внутри экранов, ViewModel или утилит.
- Во все DTO и модели данных добавлять геттеры с суффиксом `NotNull`, возвращающие non-nullable значение по умолчанию, например: `val emailNotNull: String get() = email ?: ""`, `val idNotNull: Int get() = id ?: 0`. В UI-слое использовать именно эти геттеры.
- В ключи `remember(...)` передавать конкретные стабильные поля: примитивы, строки, enum — через `*NotNull`, а не весь объект целиком. Например: `remember(user.emailNotNull, user.phoneNotNull) { user.emailNotNull.isEmpty() && user.phoneNotNull.isNotEmpty() }`.
- Вычисляемые в теле `@Composable` значения (выбор ресурса иконки через `when`, булевы флаги, формирование объектов) и переиспользуемые лямбды-обработчики (например, `handleCloseAttempt`) обязательно оборачивать в `remember(...)` с соответствующими ключами или в `derivedStateOf`, чтобы они не пересчитывались и не пересоздавались на каждую рекомпозицию.
- Никогда не объявлять голые вычисляемые переменные и лямбды (`val handleCloseAttempt = { ... }`) напрямую в теле `@Composable`.

### Отказ от устаревших методов и классов

- По возможности не использовать методы, конструкторы и классы с `@Deprecated` из стандартных библиотек Java/Kotlin/Android SDK, сторонних зависимостей и самого проекта. Всегда выбирать актуальные рекомендуемые альтернативы.

### Стабильные коллекции в UI-слое

- При передаче списков и коллекций в UI-состояния (`State`) и параметры `@Composable`-функций предпочитать неизменяемые коллекции из `kotlinx.collections.immutable`: `ImmutableList`, `PersistentList`, `ImmutableSet`, `ImmutableMap`.
- Создавать такие коллекции через `persistentListOf(...)`, `.toImmutableList()`, `.toPersistentList()` и аналогичные API.
- Стандартные `List`, `Set` и `Map` не являются стабильными типами для компилятора Compose и приводят к лишним рекомпозициям.

## 5. Git

- Заголовок и описание коммита всегда писать на английском языке.
- Начинать заголовок с префикса по типу изменения:
  - `- feature:` — новая функциональность.
  - `- fixed:` — исправление ошибки.
  - `- docs:` — документация.
  - `- proj:` — настройки проекта и сборки, например Gradle.
  - `- git:` — изменения, относящиеся к Git.

## 6. Architecture

Use the conventions adopted from Lika: organize presentation by feature, put
repository contracts ahead of their implementations, and use typed navigation and
shared design tokens. Follow the module boundaries below when adding or moving code.

| Module | Responsibility |
|---|---|
| `:app` | Compose screens, ViewModels, navigation, Android entry points, permissions, and user feedback. Use business contracts to access data and control the VPN. Direct SDK access is limited to application bootstrap and manifest integration. |
| `:uikit` | Theme, design tokens, localized labels for shared controls, and reusable Compose components. Keep screen-specific behavior, routes, and feature models in `:app`. |
| `:business` | Kotlin/JVM models, repository contracts, and workflows. Keep Android, Compose, Hilt, Room, DataStore, and VPN SDK types out of this module's API and implementation. |
| `:data` | Android implementations of business contracts, mappings, and Hilt bindings. Translate Room entities, persisted settings, SDK models, and SDK broadcast payloads here. Return typed results and leave user feedback to `:app`. |
| `:database` | Room entities, DAO queries, transactions, schemas and migrations, and the persisted settings schema. Keep storage compatibility when moving code between modules. |
| `:easy_hiddify_lib` | VPN service, tunnel and core integration, and the standalone SDK API. Keep application workflows out of the SDK and preserve its Maven/JitPack consumption. |

- Keep dependencies directed toward contracts: `:app` uses `:business`, `:data`,
  and `:uikit`; `:data` implements `:business` contracts using `:database` and the
  SDK. Neither `:business` nor `:uikit` depends on `:app`.
- Reuse existing contracts and workflows. Add a use case when it owns a rule,
  coordinates multiple operations, or is shared by entry points. Simple reads can
  go directly through a repository contract.
- Route the tile, widgets, and launcher shortcut through `QuickConnect`. Keep
  permission prompts, activity launches, and Toast messages in Android entry points.
  Keep the shared split-tunneling selection guard and VPN start serialization in
  place when changing connection or app-selection behavior.
- Preserve the subscription flow: download and preview first, then persist only on
  confirmation. Cancellation and download errors must leave saved data intact.
  Expiration is a warning; connecting and deleting remain available.

### Screen structure and UI state

- Group each screen under `ui/screens/<feature>/`. Keep its ViewModel beside the
  screen, screen-specific models in `model/`, and local components in
  `components/`. Keep shared application ViewModels in `vm/`. Map persistence and
  SDK DTOs at the data boundary; screen models are not storage DTOs.
- Use `Route` to collect state with lifecycle awareness and wire platform effects.
  Use `Content` to render `UiState` and emit typed events. Keep one state
  subscription per screen and read `state.field` directly in the layout instead of
  creating aliases. Keep transient rendering state local to Compose.
- Handle rules and commands in the ViewModel or a business workflow. Keep one-shot
  navigation, permission requests, clipboard operations, and messages separate
  from durable state. Add typed actions where the screen needs them; ordinary
  callbacks are sufficient for simple presentation-only interactions.
- Keep destinations and back-stack behavior in the typed `NavHost`. Scope
  screen ViewModels to their destinations. Keep app-wide dialogs and incoming
  import handling at the app boundary.
- Use `VpnTheme` for semantic colors and typography and Material theme roles for
  standard controls. Centralize reusable styles in `:uikit`; avoid repeating
  literal colors, font sizes, or weights in screen layouts. Preserve light/dark
  themes and the distinct connected VPN palette.

### Architecture checks

- Verify business rules with JVM tests in `:business` using fake contracts. Check
  affected Android adapters with targeted tests, and compile the relevant Hilt
  graph when bindings move between modules.
- For changes to Android entry points or storage, check the affected upgrade
  paths: saved data, existing shortcuts, tile and widget updates, and notification
  taps. Report device checks separately from compilation and unit tests.
