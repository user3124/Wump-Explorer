# Лабораторная работа №6

В данной работе требуется настроить CI/CD: автоматическую сборку, тестирование, анализ кода, сборку Docker-образа и публикацию релиза через GitHub Actions.

## Авторы

* Александр Иванчук
* ~~Виктор Шмаков~~ (перевелся)

## Скриншоты

**Уведомление в Telegram:**

<img width="749" height="167" alt="{4B599ECE-343F-419F-83B7-C43BC32250A9}" src="https://github.com/user-attachments/assets/fcd485b8-6285-4fe8-a05d-f9425c2c342f" />

**Запуск CI в GitHub Actions:**

<img width="859" height="204" alt="{28349779-09DC-41AD-9DD6-8E8FAD49061A}" src="https://github.com/user-attachments/assets/87cd8e3a-0539-4a96-bf85-3d269523ed60" />

**Проверка контейнеров локально:**

<img width="845" height="85" alt="{E1A36C1A-CFAC-400F-AEE5-DA66D8F42B17}" src="https://github.com/user-attachments/assets/9827af93-fb4e-425c-965a-3759e7e14b95" />\

Успешный запрос — код 0, Отказ в доступе — код 5:

<img width="962" height="208" alt="{EA1CBB5C-CB24-4BD2-972D-055A7D60C8CC}" src="https://github.com/user-attachments/assets/e6b7e29c-3e25-41f6-b3ae-b08d4558338e" />

Вывод справки — код 1:

<img width="777" height="54" alt="{07DBB60A-7A28-4C7B-AF7C-39C4ACEFEE48}" src="https://github.com/user-attachments/assets/3c92310e-009d-425f-8ed2-5c45818a4bf3" />
<img width="880" height="76" alt="{BF19C9B7-E1EB-4B90-9178-FF88FBBBAA5B}" src="https://github.com/user-attachments/assets/7e085263-92aa-4014-9f87-cfb0d9fdc382" />

## Инструкция по сборке и запуску

Все команды выполняются из папки `scripts/` через терминал (Git Bash или WSL).

**Инициализация базы данных:**
   ```bash
   ./init-db.sh
   ```
**Сборка проекта:**
   ```bash
   ./assembly.sh
   ```
**Запуск автоматических тестов:**
   ```bash
   ./test.sh
   ```
**Запуск модульных тестов (JUnit 5):**
   ```bash
   ./unit_test.sh
   ```
**Ручной запуск приложения:**
   ```bash
   ./run.sh -l aboba -p 1234 -a read -r A.B.C -v 10
   ```

## Docker

Сборка образа (из корня проекта):
   ```bash
   docker build -t wump-explorer:test .
   ```
Запуск контейнера с аргументами приложения:
   ```bash
   docker run --rm wump-explorer:test -l alice -p qwerty -a read -r A.B.C -v 10
   echo $?
   ```
Публичный репозиторий образов: https://hub.docker.com/r/user3124/wump-explorer

## CI/CD

- Основная ветка: `main`.
- `ci.yml` запускается при открытии и обновлении pull request в `main`.
- `cd.yml` запускается при push в `main`.
- Публикация образа и релиза выполняется только после успешной сборки, модульных тестов, тестов приложения и проверки запуска контейнеров (успех, отказ, справка).
