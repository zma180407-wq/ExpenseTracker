# Учёт личных трат

Курсовая работа по дисциплине «Разработка защищенных сетевых приложений» (СПбГУТ).

Приложение на Java для записи личных трат: ввод суммы, категории и даты, статистика
(общая сумма, суммы и доли по категориям, статистика по выбранной категории) и выгрузка
в файл Excel (Apache POI). Работает в консоли и в окне JavaFX.

## Требования

- JDK 17
- Maven 3.8+

## Сборка и запуск

```
mvn clean package
java -jar target/expense-tracker.jar          # консольный режим
java -jar target/expense-tracker.jar --gui    # окно JavaFX
```

Режим с окном собирается под ту операционную систему, на которой выполнена сборка.

## Тесты и документация

```
mvn test                  # модульные тесты JUnit 5
mvn javadoc:javadoc       # документация в target/site/apidocs/index.html
```

## Структура

- `pom.xml` — сборка (зависимости, плагины shade, javadoc, surefire)
- `src/main/java` — классы приложения
- `src/main/resources/log4j2.xml` — настройка журналирования (консоль и `logs/expense-tracker.log`)
- `src/test/java` — модульные тесты
