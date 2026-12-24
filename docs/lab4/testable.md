# Анализ тестопригодности проекта

В этой работе мы проверили, насколько удобно тестировать проект после рефакторинга, добавили модульные тесты на JUnit 5 и настроили их запуск из консоли.

## Насколько код готов к тестам

После переработки архитектуры в прошлой работе код оказался полностью готовым к модульному тестированию. Зависимости передаются в сервисы через конструкторы, поэтому в тестах мы легко подменяем базу данных на простые заглушки из `Fakes.kt`. Бизнес-логика и парсер больше не вызывают `exitProcess` и не печатают в консоль, а возвращают обычные результаты (`AccessResult`, `ParseResult`), которые удобно проверять через `assertEquals`. Правила наследования прав (`A.B.C -> A.B -> A`), лимита объема и формата ресурса изолированы в отдельных методах без привязки к консольному вводу.

| Класс / метод | Тестируем | Почему |
|---|---|---|
| `SecurityService.hashPassword` | да | чистая функция, без зависимостей |
| `AuthenticationService.authenticate` | да | зависит от `UserRepository` — подменяется `FakeUserRepository` |
| `AuthorizationService.authorize` | да | зависит от репозиториев — подменяются `Fake*Repository` |
| `AccessControlService.check` | да | композиция сервисов, проверяется порядок вызовов |
| `ResourceLimitRule.isVolumeAllowed` | да | чистая логика, граничные значения |
| `CliManager.parse` | да | не печатает и не вызывает `exitProcess`, возвращает `ParseResult` |
| `Main.kt` | нет | только сборка объектов и `exitProcess`; покрыт `../../scripts/test.sh` |
| `HelpPrinter.print` | нет | только `println`, логики нет |
| `InMemoryDatabase` | нет | статические данные, в тестах заменяется `Fakes.kt` |

## Что пришлось изменить в проекте

Сам код в `../../src` менять не пришлось, так как границы между слоями уже были разделены интерфейсами. Мы добавили в папку `lib/` библиотеку `junit-platform-console-standalone-1.12.2.jar` для запуска тестов без систем сборки и `kotlin-stdlib.jar` для запуска тестов из консоли, создали папку `tests/` с заглушками (`Fakes.kt`) и тестами (`AccessControlUnitTests.kt`), а в папку `scripts/` добавили скрипт `unit_test.sh` для их компиляции и запуска. Документация и скрипты уже были разнесены по папкам `docs/` и `scripts/`.

## Результаты выполнения тестов

### Проверяемые сценарии

1. **`SecurityServiceTest`** — проверяет вычисление SHA-256 хэша с солью (`shouldReturnConsistentSha256HashForSamePasswordAndSalt`, `shouldProduceDifferentHashesWhenSaltDiffers`).
2. **`AuthenticationServiceTest`** — проверяет успешный вход, неверный пароль и несуществующий логин (`shouldReturnSuccessWhenLoginAndPasswordAreValid`, `shouldReturnWrongPasswordWhenPasswordDoesNotMatch`, `shouldReturnUserNotFoundWhenLoginDoesNotExist`).
3. **`AuthorizationServiceTest`** — проверяет неизвестное действие, неверный формат пути, отсутствие ресурса, отказ в доступе, наследование прав от родителя к дочернему узлу, превышение объема и действие `EXECUTE` (`shouldAllowAccessWhenPermissionIsInheritedFromParentResource`, `shouldReturnVolumeExceededWhenRequestedVolumeIsAboveLimit`, `shouldCheckExecuteRule` и др.).
4. **`AccessControlServiceTest`** — проверяет порядок проверок: сначала аутентификация, затем авторизация (`shouldFailOnAuthenticationBeforeCheckingAuthorization`, `shouldReturnSuccessWhenBothAuthAndAuthzPass`).
5. **`ResourceLimitRuleTest`** — проверяет граничные значения лимита объема (`shouldAllowVolumeEqualToMaxLimit`, `shouldRejectVolumeGreaterThanMaxLimit`).
6. **`CliManagerTest`** — проверяет разбор флагов командной строки, справку `-h`, неизвестные флаги, повтор флага, длинные флаги и нечисловой объем (`shouldParseValidArgumentsIntoSuccessResult`, `shouldParseLongFlags`, `shouldReturnShowHelpWhenFlagIsRepeated`, `shouldReturnInvalidVolumeWhenVolumeIsNotAnInteger` и др.).

### Какие классы пока не тестируются и почему

Точка входа `Main.kt` только собирает объекты и вызывает `exitProcess`, поэтому её поведение проверяется интеграционным скриптом `../../scripts/test.sh`. Класс `HelpPrinter.kt` просто выводит справку в консоль и не содержит логики, а `InMemoryDatabase.kt` хранит только статический список тестовых данных, который в тестах заменяют заглушки из `Fakes.kt`.

### Итоги прогона

Всего выполнено 23 модульных теста, все 23 пройдены успешно.