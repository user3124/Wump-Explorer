# Лабораторная работа №8

В данной работе слой данных переведён на JPA/Hibernate, схема БД управляется миграциями Flyway.

## Авторы

* Александр Иванчук
* ~~Виктор Шмаков~~ (перевелся)

## Инструкция по сборке и запуску

Все команды выполняются из корня проекта через терминал (Git Bash или WSL).

**Сборка проекта:**
   ```bash
   mvn clean package -DskipTests
   ```
**Запуск приложения:**
   ```bash
   java -jar target/wump-explorer-1.0.0.jar -l alice -p qwerty -a read -r A.B.C -v 10
   echo $?
   ```
**Запуск модульных тестов:**
   ```bash
   cd scripts && bash unit_test.sh
   ```
**Запуск интеграционных тестов:**
   ```bash
   cd scripts && bash test.sh
   ```
**Логи:**
   ```bash
   cat logs/app.log
   ```

## База данных

- СУБД: H2 (файловая, `output/wump.mv.db`).
- Схема и данные создаются автоматически миграциями Flyway: `src/main/resources/db/migration/V1__init.sql`, `V2__add_relations.sql`, `V3__insert_data.sql`.
- Для сброса БД удалите `output/wump.mv.db` и запустите приложение заново.
