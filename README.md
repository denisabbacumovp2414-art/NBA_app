# NBA Teams Show

Desktop-приложение на JavaFX для просмотра информации о командах NBA, игроках, матчах, статистике, наградах и соревнованиях. Проект использует Microsoft SQL Server как локальную базу данных.

## Возможности

- просмотр списка команд и детальной информации о команде;
- просмотр игроков и карточки выбранного игрока;
- статистика игроков и матчей;
- разделы матчей, соревнований и наград;
- dashboard с агрегированной информацией;
- экспорт отчетов в `txt` и `csv`.

## Технологии

- Java 25
- JavaFX 21
- Maven
- Microsoft SQL Server
- Microsoft JDBC Driver for SQL Server

## Как открыть проект с GitHub

```powershell
git clone https://github.com/denisabbacumovp2414-art/NBA_app.git
cd NBA_app
```

После этого проект можно открыть в IntelliJ IDEA как Maven-проект.

## Запуск через Maven

На Windows:

```powershell
.\mvnw.cmd clean javafx:run
```

Если Maven установлен глобально:

```powershell
mvn clean javafx:run
```

Главный класс приложения:

```text
com.example.nba_teamsshou.HelloApplication
```

## Настройка базы данных

Приложение подключается к локальному SQL Server:

```text
jdbc:sqlserver://localhost:1433;databaseName=NBA_Teams_App
```

Используется Windows Authentication:

```text
integratedSecurity=true
```

Перед запуском нужно:

1. Установить и запустить Microsoft SQL Server.
2. Включить TCP/IP и порт `1433`, если он отключен.
3. Создать базу данных `NBA_Teams_App`.
4. Выполнить SQL-скрипт:

```text
database/NBA_Teams_App_updated.sql
```

Дополнительный скрипт для данных dashboard:

```text
database/add_finished_games_for_dashboard.sql
```

Также в корне проекта есть файл `NBA_Teams_App1.sql` с SQL-дампом базы.

## Структура проекта

```text
src/main/java/com/example/nba_teamsshou
  controllers/  JavaFX controllers
  db/           работа с базой данных
  models/       модели данных
  reports/      экспорт отчетов
  ui/           вспомогательные UI-классы

src/main/resources/com/example/nba_teamsshou
  css/          стили приложения
  images/       изображения команд, игроков, наград и соцсетей
  views/        FXML-разметка экранов

database/       SQL-скрипты базы данных
report_assets/  диаграммы для отчета
```

## Диаграммы

ER-диаграмма:

![ER diagram](report_assets/er_diagram_nba_teams_app.png)

Архитектура приложения:

![App architecture](report_assets/app_architecture.png)

UML-диаграмма классов:

![UML class diagram](report_assets/uml_class_diagram.png)

## Примечание

GitHub показывает исходный код проекта, но не запускает JavaFX-приложения в браузере. Чтобы запустить приложение, проект нужно скачать или клонировать и выполнить команду Maven локально.
