# Лабораторная работа №7

В данной работе проект переведен на Spring Boot (DI-контейнер) и Maven, добавлено логирование в файл.

## Авторы

* Александр Иванчук
* ~~Виктор Шмаков~~ (перевелся)

## Инструкция по сборке и запуску

Все команды выполняются из корня проекта через терминал (Git Bash или WSL).

**Инициализация базы данных:**
   ```bash
   cd scripts && bash init-db.sh && cd ..
   ```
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
   mvn test
   ```
**Логи:**
   ```bash
   cat logs/app.log
   ```

## Скриншоты

**Логи приложения:**

<img width="1026" height="524" alt="дщпш" src="https://github.com/user-attachments/assets/ec6df850-6a18-4a3b-99f4-678bf78c7ccb" />
