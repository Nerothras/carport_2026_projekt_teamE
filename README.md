# Carport-Projekt-Team-E
## Kør projektet lokalt

1. Opret to databaser i PostgreSQL: `carport` og `carport_test`.
2. Kør `src/main/resources/sql/01-schema.sql` og derefter `02-data.sql` på databasen `carport`.
3. Start `Main` og åbn http://localhost:7070.

Testene opretter selv tabellerne i `carport_test`, hver gang de kører.

## Miljøvariabler

Uden miljøvariabler bruges den lokale database med brugeren `postgres` og passwordet `postgres`. På Digital Ocean sættes:

| Variabel | Eksempel |
|---|---|
| `JDBC_CONNECTION_STRING` | `jdbc:postgresql://localhost:5432/carport` |
| `JDBC_USER` | databasebrugeren |
| `JDBC_PASSWORD` | databasepasswordet |

## Struktur (MVC)

| Package | Ansvar |
|---|---|
| `controllers` | Tager imod HTTP-kald, vælger template og sender data videre til services |
| `services` | Forretningslogik og validering. Kender ikke til HTTP eller SQL |
| `persistence` | Al SQL og forbindelsen til databasen |
| `entities` | Objekter, der bliver sendt mellem lagene, fx `User` |
| `exceptions` | Egne fejltyper til database- og valideringsfejl |
| `config` | Opsætning af Thymeleaf |
