# CipherTrainer

JavaFX app for learning classical and stream ciphers (lessons, timed challenges, achievements). PostgreSQL + Spring JDBC.

## Run
```
docker compose up -d          # PostgreSQL + schema + demo data
mvn clean javafx:run          # the app
mvn test                      # DAO tests (Testcontainers, needs Docker)
```
Reset demo data: `docker compose down -v && docker compose up -d`

Database settings: `src/main/resources/application.properties` or env `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## Demo logins
| user | password | role |
|---|---|---|
| admin | admin123 | administrator |
| demo | demo123 | user with some history |

## Files
- `src/main/resources/db/schema.sql`, `data.sql` – database and demo data
- `src/main/resources/fxml`, `css`, `i18n` – windows, light/dark theme, EN/SK/UK texts