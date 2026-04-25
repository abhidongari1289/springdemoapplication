# Family League Backend

Family League is a Spring Boot backend platform for family and friends to predict outcomes of real league seasons, matches, tosses, players of the match, and final team rankings.

This repository is a backend-only service with JWT authentication, role-based access, PostgreSQL persistence, configurable scoring, prediction locks, async leaderboard processing, scheduled email notifications, audit fields, soft delete, and OpenAPI/Swagger documentation.

Start here:

- [Project Blueprint](docs/PROJECT_BLUEPRINT.md)
- [API Documentation](docs/API.md)
- [Swagger Testing Guide — Step by Step](docs/SWAGGER_TESTING_GUIDE.md)

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 4.0.6 |
| Security | Spring Security 6 + JWT (jjwt 0.12.6) |
| Database | PostgreSQL 14+ |
| ORM | Spring Data JPA / Hibernate |
| API Docs | springdoc-openapi 3.0.3 |
| Async | @Async + @EnableAsync |
| Scheduler | @Scheduled + @EnableScheduling |
| Build | Maven |

## Local Database

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/familyleague
spring.datasource.username=abhi
spring.datasource.password=
```

Schema is created/updated automatically (`ddl-auto=update`). No migration scripts needed.

## Default Users (Seeded on First Startup)

| Email | Password | Role |
| --- | --- | --- |
| admin@familyleague.local | admin1234 | ADMIN |
| user@familyleague.local | user1234 | USER |

Seed data also creates: Family Premier League, FPL 2026 season, 4 teams, 5 players each, 2 matches.

## Swagger / OpenAPI

After starting the app, open:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Health check: http://localhost:8080/api/system/health

**Quick Auth in Swagger:**
1. `POST /api/auth/login` with admin credentials → copy `token`
2. Click **Authorize** (top right) → paste token → **Authorize**
3. All endpoints are now callable

See [SWAGGER_TESTING_GUIDE.md](docs/SWAGGER_TESTING_GUIDE.md) for a full step-by-step walkthrough of every API.

## Run Locally

```bash
# Start PostgreSQL and create database
createdb familyleague

# Run from STS or:
./mvnw spring-boot:run

# Run tests
./mvnw test
```

## Logs

Console output and rolling file logs:

```text
logs/family-league.log
```

Daily rotation, 30-day retention, 500 MB total cap.

## Scheduled Jobs

| Job | Interval | Description |
| --- | --- | --- |
| Send pending emails | 60 seconds | Delivers queued `email_notification` records |
| Retry failed emails | 5 minutes | Retries emails in FAILED status |
| Prediction reminders | 15 minutes | Reminds users to predict before match lock |

## API Groups (Swagger Tags)

```text
0. My Profile
1. Authentication
2. League (Admin)
3. Season (Admin + User)
4. Team (Admin + User)
5. Player (Admin + User)
6. Match (Admin + User)
7. Prediction
8. Result (Admin)
9. Leaderboard
10. Lookup
11. Notification (Admin)
System
```
