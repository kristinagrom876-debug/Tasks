# Tasks

Android-приложение для планирования задач по датам. Проект выполнен в рамках контрольного задания лабораторной работы №9.

## Возможности

- создание задач с названием, временем и описанием;
- просмотр задач на выбранную дату;
- просмотр деталей задачи;
- редактирование и удаление задачи с подтверждением;
- переход между датами стрелками и выбор даты через календарь;
- сортировка по дате (по возрастанию и убыванию) и по алфавиту;
- сохранение выбранной даты и режима сортировки после перезапуска приложения.

## Скриншоты

| Главный экран | Добавление задачи |
|:---:|:---:|
| <img src="docs/screenshots/01-main.png" width="280"> | <img src="docs/screenshots/02-add.png" width="280"> |
| Список задач на выбранную дату, переключение дат и сортировки. | Форма создания задачи: название, время и описание. |

| Редактирование задачи | Выбор даты через календарь |
|:---:|:---:|
| <img src="docs/screenshots/03-edit.png" width="280"> | <img src="docs/screenshots/04-calendar.png" width="280"> |
| Изменение названия, времени и описания существующей задачи. | Календарь для перехода на любую дату начиная с текущей. |

## Реализация

Приложение построено по схеме MVVM.

- **Room** хранит задачи: сущность `Task`, `TaskDao` и `TasksDatabase`. Сортировка выполняется SQL-запросами с `ORDER BY`.
- **Preferences DataStore** хранит выбранную дату и режим сортировки. Экземпляр `DataStore<Preferences>` передаётся в `OfflineTasksRepository` через конструктор.
- **Repository** объединяет потоки даты и сортировки, а затем переключает запрос к DAO через `flatMapLatest`.
- **ViewModel** формирует `StateFlow` с состоянием экрана. `TasksViewModel` объединяет дату, сортировку и список задач, `TaskEditViewModel` отвечает за создание и редактирование, `TaskDetailsViewModel` — за детали и удаление.
- **Jetpack Compose** используется для интерфейса: главный экран, форма задачи, экран деталей, диалог календаря и диалог подтверждения удаления.
- **AppContainer** вручную создаёт зависимости и передаёт репозиторий во ViewModel через `AppViewModelProvider`.

## Технологии

| Компонент | Версия |
|---|---|
| Kotlin | 2.1.21 |
| Android Gradle Plugin | 8.8.0 |
| Jetpack Compose BOM | 2024.12.01 |
| Navigation Compose | 2.8.5 |
| Room | 2.7.1 |
| KSP | 2.1.21-2.0.1 |
| Preferences DataStore | 1.1.6 |
| minSdk / targetSdk | 26 / 35 |

## Структура проекта

```text
app/src/main/java/com/example/tasks/
├── MainActivity.kt
├── TasksApplication.kt
├── data/
│   ├── AppContainer.kt
│   ├── OfflineTasksRepository.kt
│   ├── SettingsDataStore.kt
│   ├── Task.kt
│   ├── TaskDao.kt
│   ├── TasksDatabase.kt
│   └── TasksRepository.kt
└── ui/
    ├── AppViewModelProvider.kt
    ├── TasksApp.kt
    ├── TasksScreen.kt
    ├── TasksViewModel.kt
    ├── TaskEditScreen.kt
    ├── TaskEditViewModel.kt
    ├── TaskDetailsScreen.kt
    └── TaskDetailsViewModel.kt
```

## Запуск

1. Открыть проект в Android Studio.
2. Дождаться синхронизации Gradle.
3. Запустить конфигурацию `app` на эмуляторе или устройстве с Android 8.0 (API 26) и выше.

## Итог

В приложении реализованы создание, просмотр, редактирование и удаление задач, работа с датами и календарём, три режима сортировки, а также сохранение пользовательских настроек между запусками.
