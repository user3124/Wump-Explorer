
# План работы с базой данных (ЛР5)

## Сущности и связи

- **users** — пользователь: `login` (PK), `hash`, `salt`.
- **resources** — ресурс: `path` (PK), `max_volume`.
- **permissions** — право пользователя на действие над ресурсом: `login`, `resource`, `action` (составной PK), FK на `users` и `resources`.

Связи: один пользователь — много прав; один ресурс — много прав. Право наследуется потомками (`A` → `A.B` → `A.B.C`) на уровне бизнес-логики, а не БД.

```mermaid
erDiagram
    USERS ||--o{ PERMISSIONS : has
    RESOURCES ||--o{ PERMISSIONS : granted_on
    USERS {
        string login PK
        string hash
        string salt
    }
    RESOURCES {
        string path PK
        int max_volume
    }
    PERMISSIONS {
        string login PK, FK
        string resource PK, FK
        string action PK
    }
```

## Техническая часть

- СУБД: **H2** (встроенная файловая, `jdbc:h2:file:../output/wump`).
- Драйвер: `h2-*.jar` в `lib/`.
- Инициализация: `scripts/init-db.sh` запускает `org.h2.tools.RunScript` на `scripts/init.sql` (создание таблиц + наполнение).
- Подключение в коде: `DriverManager.getConnection(url, "sa", "")` в `JdbcDatabase`.

## Планируемые изменения в коде

- `infrastructure/database/JdbcDatabase` вместо `InMemoryDatabase` — реализует `UserRepository`, `ResourceRepository`, `PermissionRepository` через JDBC.
- `AccessResult` — новые значения `DB_CONNECTION_ERROR`, `SQL_ERROR`.
- `Main.toExitCode` — коды 9 и 10.
- `Main.runApplication` — `try/catch` вокруг `check`, `SQLException` → код 9 или 10.
- Скрипты `assembly.sh`, `run.sh`, `unit_test.sh` — `h2-*.jar` в classpath.
- `scripts/init-db.sh`, `scripts/init.sql` — инициализация БД.
