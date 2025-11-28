# Тренировка по многопоточности в Java

Учебный проект для изучения и практики работы с многопоточностью в Java.

## 📚 Описание проекта

Проект содержит серию практических упражнений для освоения:
- Создания и управления потоками
- Синхронизации и конкурентного доступа
- Современных подходов к многопоточному программированию

## 🏗️ Структура проекта
Backand
src/main/java/
├── controller/              # Сервлеты
│   ├── CodeExecutionServlet.java     # Выполнение кода
│   ├── ExerciseServlet.java          # Страница упражнения
│   ├── ExercisesServlet.java         # Список упражнений
│   ├── HomeServlet.java              # Главная страница
│   ├── LoginServlet.java             # Авторизация
│   ├── LogoutServlet.java            # Выход
│   ├── ProgressServlet.java          # Сохранение прогресса
│   ├── RegisterServlet.java          # Регистрация
│   └── UserProgressServlet.java      # Прогресс пользователя
├── db/                      # Data Access Layer
│   ├── ThreadExerciseDB.java         # Упражнения
│   ├── UserDB.java                   # Пользователи
│   └── UserProgressDB.java           # Прогресс
├── filter/                  # Фильтры
│   ├── AuthFilter.java               # Аутентификация
│   └── LocaleFilter.java             # Локализация
├── model/                   # Модели данных
│   ├── CodeExecutionRequest.java     # Запрос выполнения кода
│   ├── CodeExecutionResponse.java    # Ответ выполнения
│   ├── ThreadExercise.java           # Упражнение
│   ├── ThreadInfo.java               # Информация о потоке
│   ├── User.java                     # Пользователь
│   └── UserProgress.java             # Прогресс
├── service/                 # Бизнес-логика
│   ├── CodeExecutionService.java     # Сервис выполнения кода
│   ├── CompilationResult.java        # Результат компиляции
│   ├── JavaCodeCompiler.java         # Компилятор Java
│   ├── StrictThreadTracker.java      # Трекер потоков
│   ├── ThreadAnalysisResult.java     # Результат анализа
│   └── ThreadCodeAnalyzer.java       # Анализатор кода
└── util/                    # Утилиты
    ├── DatabaseConnection.java       # Подключение к БД
    ├── PasswordUtil.java             # Хеширование паролей
    └── CharacterEncodingFilter.java  # Кодировка
Frontend
src/main/webapp/
├── views/                  # JSP страницы
│   ├── exercise.jsp        # Страница упражнения
│   ├── exercises.jsp       # Список упражнений
│   ├── footer.jsp          # Подвал
│   ├── header.jsp          # Шапка
│   ├── index.jsp           # Главная
│   ├── login.jsp           # Вход
│   ├── progress.jsp        # Прогресс
│   └── register.jsp        # Регистрация
├── WEB-INF/
│   └── web.xml             # Конфигурация
└── resources/
    ├── messages_en.properties  # Английские тексты
    └── messages_ru.properties  # Русские тексты

## 🎯 Упражнения

### Упражнение 1: Базовые потоки
- Создание потоков через `Thread` и `Runnable`
- Управление жизненным циклом потока
- Проверка выполнения в отдельных потоках через stack trace

### Упражнение 2: Синхронизация
- Использование `synchronized`
- Блокировки `ReentrantLock`
- Решение проблемы race condition

## 🛠️ Технологии и библиотеки

- **Java 8+** 

## 🚀 Запуск проекта

### Требования
- Java JDK 8 или выше
- Maven 3.6+ (опционально)
