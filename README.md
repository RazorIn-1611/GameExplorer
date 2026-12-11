# Game Explorer

Android-каталог видеоигр на Kotlin и Jetpack Compose.

- Каталог с постерами, жанрами, автоподгрузкой и обновлением жестом вниз.
- Детали с большим изображением, скриншотами, жанрами, платформами и тегами.
- Поиск по названию среди загруженных игр. Кнопка «Искать дальше» загружает следующую страницу. В документированном API отдельного поиска по всему каталогу нет.

## Сборка и запуск

Нужны JDK 17 или новее, Android SDK Platform 36, Build Tools 36.0.0 и интернет. Минимальная версия Android для приложения — 7.0 (API 24).

1. Откройте корень проекта в Android Studio и выберите JDK 17 или новее для Gradle.
2. Укажите путь к SDK через Android Studio или переменную окружения ANDROID_HOME.
3. Выберите эмулятор или телефон и запустите конфигурацию app.

Сборка в PowerShell

    .\gradlew.bat :app:assembleDebug

APK появится в app/build/outputs/apk/debug/app-debug.apk. На macOS и Linux запустите те же задачи через ./gradlew.

## Устройство проекта

- data — Retrofit, модели API и курсорная пагинация через Paging 3.
- domain — модель игры и поиск по названию.
- presentation — MVI поверх ViewModel, Compose Material 3, Navigation Compose и Coil. Зависимости предоставляет Koin.

Данные приходят из [JSON Fakery](https://jsonfakery.com/games). Размер страницы — 20 игр, конец выдачи определяется по курсору ответа. ViewModel хранит страницы при пересоздании экрана, а SavedStateHandle восстанавливает поле поиска и выбранную игру.
