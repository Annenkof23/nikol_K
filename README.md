# Google Sheets Telegram App

Android приложение для отображения данных из Google Таблиц с авторизацией через Telegram.

## Возможности

- 🔐 Безопасная авторизация через Telegram Bot API
- 📊 Просмотр данных из Google Таблиц
- 🔄 Автоматическое обновление данных
- 💾 Кэширование для офлайн-доступа
- 🎨 Современный UI с Material Design 3

## Настройка

### 1. Telegram Bot

1. Создайте бота через [@BotFather](https://t.me/botfather)
2. Получите токен бота
3. Замените `YOUR_BOT_TOKEN_HERE` в `TelegramAuthRepositoryImpl.kt`

### 2. Google Sheets API

1. Перейдите в [Google Cloud Console](https://console.cloud.google.com/)
2. Создайте новый проект или выберите существующий
3. Включите Google Sheets API
4. Создайте API ключ
5. Замените `YOUR_GOOGLE_SHEETS_API_KEY` в `GoogleSheetsRepositoryImpl.kt`
6. Замените `YOUR_SPREADSHEET_ID` на ID вашей таблицы

### 3. Настройка таблицы

1. Создайте Google Таблицу
2. Сделайте её доступной для чтения (или настройте OAuth)
3. Скопируйте ID таблицы из URL

## Структура проекта

```
app/
├── src/main/java/com/example/googlesheetstelegramapp/
│   ├── data/
│   │   ├── model/           # Модели данных
│   │   └── repository/      # Репозитории для работы с данными
│   ├── ui/
│   │   ├── screen/          # Экраны приложения
│   │   ├── theme/           # Тема приложения
│   │   └── viewmodel/       # ViewModel для управления состоянием
│   └── MainActivity.kt      # Главная активность
└── src/main/res/            # Ресурсы приложения
```

## Технологии

- **Kotlin** - основной язык программирования
- **Jetpack Compose** - современный UI фреймворк
- **Material Design 3** - дизайн-система
- **ViewModel** - управление состоянием
- **DataStore** - хранение пользовательских данных
- **Retrofit** - HTTP клиент
- **Google Sheets API** - работа с таблицами
- **Telegram Bot API** - авторизация

## Сборка

1. Клонируйте репозиторий
2. Откройте проект в Android Studio
3. Настройте API ключи (см. раздел "Настройка")
4. Соберите проект: `./gradlew assembleDebug`

## Использование

1. Запустите приложение
2. Нажмите "Войти через Telegram"
3. Авторизуйтесь через Telegram Web App
4. Просматривайте данные из Google Таблиц

## Безопасность

- Все API ключи должны храниться в безопасном месте
- В продакшене используйте OAuth для Google Sheets API
- Проверяйте подпись данных от Telegram
- Не храните чувствительные данные в коде

## Лицензия

MIT License