# Carcassone

Настольная игра «Каркассон» с графическим интерфейсом на JavaFX. Построена на Spring Boot и Maven.

## Об авторстве

Проект создан самостоятельно, без использования ИИ-агентов.

## Актуальный статус

Было осуществлено тестирование реальной игрой двумя игроками, существуют баги, требующие исправления.

## Стек

- Java 17
- JavaFX 17 (интерфейс, FXML)
- Spring Boot 3.1 (сервисы, конфигурация через `application.yml`)
- Spring Data JPA, Lombok

## Запуск

Требуется JDK 17 и Maven (или встроенный `mvnw`).

```bash
./mvnw clean javafx:run
```

Или сборка исполняемого JAR:

```bash
./mvnw clean package
```

## Структура

- `src/main/java/com/konruvikt/carcassone` — логика игры, контроллеры и сервисы
- `src/main/resources/com/konruvikt/carcassone` — FXML-разметка и изображения (плитки и мипл)
- `config/checkstyle` — правила Checkstyle
