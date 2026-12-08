# Архитектура EMORA 2.0

## Слои приложения

```mermaid
flowchart TB
    UI[Presentation: Jetpack Compose screens] --> NAV[Navigation]
    NAV --> AUTH[Firebase Authentication]
    UI --> REPO[Repositories]
    REPO --> FIRE[Cloud Firestore]
    REPO --> STORAGE[Firebase Storage]
    UI --> ML[ML Kit Translation]
    UI --> LOCAL[Android local services]
    LOCAL --> ROOM[Firestore disk cache]
    LOCAL --> WORK[WorkManager reminders]
    LOCAL --> FCM[Firebase Cloud Messaging]
```

## Основные пользовательские потоки

```mermaid
flowchart TD
    START[Запуск EMORA] --> AUTH{Пользователь авторизован?}
    AUTH -- Нет --> LOGIN[Вход / Регистрация / Гость]
    LOGIN --> FIREAUTH[Firebase Auth]
    FIREAUTH --> HOME[Главная и нижняя навигация]
    AUTH -- Да --> HOME
    HOME --> COURSES[Курсы и уроки]
    HOME --> DICT[Словарь]
    HOME --> CARDS[Карточки]
    HOME --> TRANSLATE[Переводчик]
    HOME --> PROFILE[Профиль и настройки]
    PROFILE --> THEME[Светлая / тёмная тема]
    PROFILE --> REMIND[Локальные напоминания]
```

## Структура каталогов

- `navigation/` — переходы между экранами и проверка состояния Firebase Auth.
- `screens/` — Compose-экраны авторизации, главной, курсов, урока, словаря, карточек, переводчика и профиля.
- `data/` — репозитории словаря, карточек, прогресса, достижений и облачного профиля.
- `data/courses/` — модели и каталог курсов.
- `notifications/` — WorkManager-напоминания и обработчик FCM.
- `ui/theme/` — палитра и светлая/тёмная Material 3 темы.
- `res/` — ресурсы Android и манифест.

## Схема Firestore

```mermaid
erDiagram
    USERS ||--o{ DICTIONARY : contains
    USERS ||--o{ FLASHCARDS : contains
    USERS ||--|| PROGRESS : stores
    USERS ||--o{ DEVICE_TOKENS : registers
    USERS ||--|| PROFILE : stores
    USERS {
        string uid PK
        string email
        string displayName
        string photoUrl
    }
    DICTIONARY {
        string id PK
        string word
        string translation
        string example
        long createdAt
    }
    FLASHCARDS {
        string id PK
        string word
        string translation
        string status
    }
    PROGRESS {
        int completedLessons
        int correctAnswers
        string currentLevel
        array completedLessonIds
    }
    DEVICE_TOKENS {
        string token PK
        long updatedAt
    }
    PROFILE {
        string name
        string email
        string photoUrl
    }
```

Фактические коллекции: `users/{uid}`, подколлекции `dictionary`, `flashcards`, `achievements`, `deviceTokens`, документ `progress/main`. Поля отдельных документов определяются соответствующими data-классами и репозиториями.

## Офлайн и синхронизация

Firestore Android SDK использует локальный дисковый кэш. Записи, сделанные при отсутствии сети, ставятся SDK в очередь и отправляются после восстановления соединения. Это не заменяет локальную БД Room: каталог курсов находится в коде приложения, а пользовательские облачные данные доступны из кэша только после их предварительной загрузки. Перевод ML Kit может требовать предварительной загрузки языковой модели. Загрузка фото в Firebase Storage, регистрация, восстановление пароля и получение новых push-сообщений требуют сети.
