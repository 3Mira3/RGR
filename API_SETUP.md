# Інструкція з отримання TMDb API ключа

## Крок 1: Реєстрація на TMDb

1. Перейдіть на сайт [The Movie Database (TMDb)](https://www.themoviedb.org/)
2. Натисніть кнопку **"Sign Up"** (Зареєструватися)
3. Заповніть форму реєстрації:
   - Username (ім'я користувача)
   - Email
   - Password (пароль)
4. Підтвердіть email адресу (перевірте пошту)

## Крок 2: Створення API ключа

1. Після входу в акаунт, перейдіть до [Settings > API](https://www.themoviedb.org/settings/api)
2. Натисніть на **"Request an API Key"** (Запросити API ключ)
3. Виберіть тип застосування: **"Developer"** (Розробник)
4. Заповніть форму:
   - **Application Name**: Multiplex Chernihiv (або будь-яка назва)
   - **Application URL**: https://github.com (або ваш сайт)
   - **Application Summary**: Опис вашого додатку
5. Прийміть умови використання
6. Натисніть **"Submit"** (Відправити)

## Крок 3: Отримання API ключа

1. Після затвердження заявки (зазвичай миттєво), ви побачите ваш **API Key (v3 auth)**
2. Скопіюйте цей ключ

## Крок 4: Додавання API ключа в проект

1. Відкрийте файл `app/src/main/java/com/example/rgr/di/AppModule.kt`
2. Знайдіть рядок:
   ```kotlin
   private const val API_KEY = "YOUR_API_KEY_HERE"
   ```
3. Замініть `YOUR_API_KEY_HERE` на ваш реальний API ключ:
   ```kotlin
   private const val API_KEY = "ваш_api_ключ_тут"
   ```

## Крок 5: Перевірка роботи

1. Запустіть додаток
2. Перевірте Logcat - ви повинні побачити успішні HTTP запити
3. Якщо виникають помилки 401 (Unauthorized), перевірте правильність API ключа

## Важливо!

- **НЕ публікуйте** ваш API ключ у публічних репозиторіях
- Якщо ви використовуєте Git, додайте `AppModule.kt` до `.gitignore` або використовуйте змінні середовища
- API ключ безкоштовний для особистого використання

## Приклад використання в Postman

Для тестування API використовуйте наступний запит:

```
GET https://api.themoviedb.org/3/movie/now_playing?api_key=ВАШ_API_КЛЮЧ&language=uk-UA&page=1
```

Замініть `ВАШ_API_КЛЮЧ` на ваш реальний ключ.

## Документація TMDb API

Повна документація доступна на: https://developers.themoviedb.org/3/getting-started/introduction

