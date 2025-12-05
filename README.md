# Multiplex Чернігів - Android додаток

Додаток для перегляду інформації про фільми, які є зараз у прокаті та будуть у майбутньому в кінотеатрі Multiplex Чернігів.

## Опис проекту

Цей додаток інтегрується з TMDb API для отримання даних про фільми та надає наступний функціонал:

- **Зараз у прокаті** - список фільмів, які зараз показуються в кінотеатрі
- **Незабаром** - список фільмів, які будуть у прокаті
- **Wishlist** - збережені фільми користувача (локально)
- **Бронювання квитків** - посилання на сайт для бронювання
- **Повернення квитків** - посилання на сайт для повернення
- **Формати показу** - інформація про формати (3D, 2D, SDH, тощо)
- **Про кінотеатр** - контактна інформація, розклад роботи, план евакуації

## Архітектура

Проект використовує архітектуру **MVVM** з паттерном **Repository** та **offline-first** підходом:

- **UI Layer**: Fragments, Adapters, ViewModels
- **Data Layer**: Repository, Room Database, Retrofit API
- **Domain Layer**: Models, Use Cases (опціонально)

### Технології

- **Retrofit** - для HTTP запитів до TMDb API
- **Room** - для локального кешування даних
- **Coroutines & Flow** - для асинхронної роботи
- **Navigation Component** - для навігації між екранами
- **ViewBinding** - для роботи з layout
- **Glide** - для завантаження зображень
- **Material Design** - для UI компонентів

## Налаштування

### 1. Отримання API ключа TMDb

1. Зареєструйтеся на [TMDb](https://www.themoviedb.org/)
2. Перейдіть до [Settings > API](https://www.themoviedb.org/settings/api)
3. Створіть новий API ключ
4. Скопіюйте API ключ

### 2. Додавання API ключа в проект

Відкрийте файл `app/src/main/java/com/example/rgr/di/AppModule.kt` та замініть:

```kotlin
private const val API_KEY = "YOUR_API_KEY_HERE"
```

на ваш реальний API ключ:

```kotlin
private const val API_KEY = "ваш_api_ключ_тут"
```

### 3. Збірка проекту

1. Відкрийте проект в Android Studio
2. Дозвольте Gradle синхронізувати залежності
3. Запустіть проект на емуляторі або реальному пристрої

## Структура проекту

```
app/src/main/java/com/example/rgr/
├── data/
│   ├── local/
│   │   ├── dao/          # Room DAO інтерфейси
│   │   ├── database/     # Room Database
│   │   └── model/        # Room Entity моделі
│   ├── remote/
│   │   ├── api/          # Retrofit API інтерфейси
│   │   └── model/        # DTO моделі для API
│   └── repository/       # Repository реалізація
├── di/                    # Dependency Injection
└── ui/
    ├── home/              # Екран "Зараз у прокаті"
    ├── upcoming/          # Екран "Незабаром"
    ├── detail/            # Екран деталей фільму
    ├── wishlist/          # Екран Wishlist
    ├── booking/           # Екран бронювання
    ├── return_tickets/     # Екран повернення
    ├── formats/           # Екран форматів
    ├── about/             # Екран про кінотеатр
    ├── main/              # MainActivity та MainFragment
    └── model/             # UI моделі
```

## Особливості реалізації

### Offline-first підхід

Додаток працює за принципом **offline-first**:

1. При відкритті додатку спочатку показуються дані з локальної бази (Room)
2. Паралельно виконується запит до API для оновлення даних
3. При отриманні нових даних вони зберігаються в Room та оновлюють UI
4. Якщо інтернет відсутній, користувач все одно бачить кешовані дані

### Repository Pattern

`MoviesRepository` абстрагує джерела даних:
- `getNowPlayingMovies()` - повертає Flow з фільмами зараз у прокаті
- `getUpcomingMovies()` - повертає Flow з фільмами, які будуть у прокаті
- `refreshNowPlayingMovies()` - оновлює дані з API
- `toggleWishlist()` - додає/видаляє фільм з wishlist

### Обробка помилок

- Обробка відсутності інтернету (показ кешованих даних)
- Обробка помилок API (401, 429, тощо)
- Логування помилок для дебагу

## API Endpoints

Додаток використовує наступні endpoints TMDb API:

- `GET /movie/now_playing` - фільми зараз у прокаті
- `GET /movie/upcoming` - фільми, які будуть у прокаті
- `GET /movie/{movie_id}` - деталі конкретного фільму

Всі запити вимагають API ключ у параметрі `api_key`.

## Скріншоти запитів

Для демонстрації роботи з API можна використати:

1. **Postman** - для тестування endpoints
2. **Logcat** - для перегляду логів HTTP запитів (увімкнено через HttpLoggingInterceptor)

Приклад запиту в Postman:
```
GET https://api.themoviedb.org/3/movie/now_playing?api_key=YOUR_API_KEY&language=uk-UA&page=1
```

## Вимоги

- Android Studio Hedgehog або новіша
- Min SDK: 24 (Android 7.0)
- Target SDK: 36
- Kotlin 2.0.21+

## Автор

Створила для РГР з предмету "Програмування мобільних пристроїв" Романенко Мирослава, студент групи КІ-221.

## Ліцензія

Цей проект створено в навчальних цілях.

