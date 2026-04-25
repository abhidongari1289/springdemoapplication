# API Documentation

The project uses springdoc-openapi 3.0.3 with Swagger UI.

## Local URLs

```text
Swagger UI:   http://localhost:8080/swagger-ui.html
OpenAPI JSON: http://localhost:8080/v3/api-docs
Health:       http://localhost:8080/api/system/health
Info:         http://localhost:8080/api/system/info
```

## Authentication

All endpoints except `/api/auth/**` require a JWT Bearer token.

**Demo credentials (seeded on first startup):**

| Email | Password | Role |
| --- | --- | --- |
| admin@familyleague.local | admin1234 | ADMIN |
| user@familyleague.local | user1234 | USER |

**How to authenticate in Swagger UI:**
1. Expand **"1. Authentication"** → `POST /api/auth/login`
2. Click **Try it out**, enter `{"email":"admin@familyleague.local","password":"admin1234"}`
3. Execute. Copy the `token` value from the response.
4. Click **Authorize** (top-right lock icon).
5. Paste the token (no `Bearer ` prefix). Click **Authorize → Close**.
6. All subsequent requests will include the header automatically.

---

## Common Response Envelope

All endpoints return:

```json
{
  "success": true,
  "message": "...",
  "data": {}
}
```

Error responses:

```json
{
  "timestamp": "2026-04-25T10:30:00Z",
  "traceId": "abc-123",
  "status": 400,
  "errorCode": "PREDICTION_LOCKED",
  "message": "Prediction window is closed for this match.",
  "path": "/api/matches/10/predictions"
}
```

Paginated list responses:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5
}
```

---

## API Groups (Swagger Tags)

APIs are grouped in Swagger UI in this order:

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

---

## Full Endpoint Reference

### 0. My Profile

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| GET | `/api/me` | Authenticated | View own profile (email, displayName, avatarName) |
| PUT | `/api/me` | Authenticated | Update displayName and avatarName |

`PUT /api/me` request body:

```json
{
  "displayName": "Alex",
  "avatarName": "avatar_01"
}
```

---

### 1. Authentication

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | Register a new user account |
| POST | `/api/auth/login` | Public | Login and receive JWT token |

`POST /api/auth/register` request body:

```json
{
  "email": "newuser@example.com",
  "password": "secret1234",
  "displayName": "New User"
}
```

`POST /api/auth/login` request body:

```json
{
  "email": "admin@familyleague.local",
  "password": "admin1234"
}
```

Response includes `token`. Use this in Authorize.

---

### 2. League (Admin)

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/admin/leagues` | ADMIN | Create a new league |
| GET | `/api/admin/leagues` | ADMIN | List all leagues |
| GET | `/api/admin/leagues/{id}` | ADMIN | Get league by ID |

`POST /api/admin/leagues` request body:

```json
{
  "leagueCode": "IPL",
  "leagueName": "Indian Premier League",
  "description": "Annual T20 cricket league"
}
```

---

### 3. Season (Admin + User)

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/admin/seasons` | ADMIN | Create a season under a league |
| GET | `/api/seasons` | Authenticated | List seasons (supports `?page=0&size=10&sort=seasonYear,desc`) |
| GET | `/api/seasons/{id}` | Authenticated | Get season by ID |
| PUT | `/api/admin/seasons/{id}/close` | ADMIN | Close a season permanently |

`POST /api/admin/seasons` request body:

```json
{
  "leagueId": 1,
  "seasonCode": "IPL_2026",
  "seasonName": "IPL 2026",
  "seasonYear": 2026,
  "startDate": "2026-03-22",
  "endDate": "2026-05-25"
}
```

**Pagination** (optional, add query params):

```text
GET /api/seasons?page=0&size=5&sort=seasonYear,desc
```

Without `page` param returns the full list.

---

### 4. Team (Admin + User)

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/admin/teams` | ADMIN | Create a team (master) |
| GET | `/api/admin/teams` | ADMIN | List all teams |
| POST | `/api/admin/seasons/{seasonId}/teams` | ADMIN | Register a team into a season |
| GET | `/api/seasons/{seasonId}/teams` | Authenticated | List teams in a season |

`POST /api/admin/teams` request body:

```json
{
  "teamCode": "CSK",
  "teamName": "Chennai Super Kings"
}
```

`POST /api/admin/seasons/{seasonId}/teams` request body:

```json
{
  "teamId": 1,
  "seedNumber": 1
}
```

---

### 5. Player (Admin + User)

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/admin/players` | ADMIN | Create a player (master) |
| GET | `/api/admin/players` | ADMIN | List all players |
| POST | `/api/admin/seasons/{seasonId}/teams/{teamId}/players` | ADMIN | Add player to a team in a season |
| GET | `/api/seasons/{seasonId}/teams/{teamId}/players` | Authenticated | List players in a team for a season |

`POST /api/admin/players` request body:

```json
{
  "playerCode": "DHONI",
  "playerName": "MS Dhoni"
}
```

`POST /api/admin/seasons/{seasonId}/teams/{teamId}/players` request body:

```json
{
  "playerId": 1
}
```

---

### 6. Match (Admin + User)

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/admin/seasons/{seasonId}/matches` | ADMIN | Schedule a match |
| GET | `/api/seasons/{seasonId}/matches` | Authenticated | List matches (supports `?page=0&size=10`) |
| GET | `/api/matches/{id}` | Authenticated | Get match by ID |

`POST /api/admin/seasons/{seasonId}/matches` request body:

```json
{
  "matchNumber": 1,
  "teamAId": 1,
  "teamBId": 2,
  "venue": "Wankhede Stadium",
  "startTime": "2026-05-01T14:00:00Z",
  "predictionLockOffsetMinutes": 60
}
```

`predictionLockOffsetMinutes` defaults to 60 if omitted. Lock time = `startTime - offset`.

**Pagination** (optional):

```text
GET /api/seasons/1/matches?page=0&size=5
```

---

### 7. Prediction

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/matches/{matchId}/predictions` | Authenticated | Submit/update match prediction |
| GET | `/api/matches/{matchId}/predictions/me` | Authenticated | View own prediction for a match |
| GET | `/api/matches/{matchId}/predictions` | Authenticated | View all predictions (visible only after lock) |
| POST | `/api/seasons/{seasonId}/ranking-predictions` | Authenticated | Submit/update league ranking prediction |
| GET | `/api/seasons/{seasonId}/ranking-predictions/me` | Authenticated | View own ranking prediction |

`POST /api/matches/{matchId}/predictions` request body:

```json
{
  "predictionItems": [
    {
      "predictionTypeCode": "MATCH_WINNER",
      "predictedTeamId": 1
    },
    {
      "predictionTypeCode": "TOSS_WINNER",
      "predictedTeamId": 2
    },
    {
      "predictionTypeCode": "PLAYER_OF_MATCH",
      "predictedPlayerId": 5
    }
  ]
}
```

**Rules:**
- Must be submitted before `predictionLockAt`.
- `PLAYER_OF_MATCH` — the player must be in teamA or teamB's squad for this season.
- `MATCH_WINNER` / `TOSS_WINNER` — the teamId must be teamA or teamB of the match.
- Can be re-submitted before lock (upsert behaviour).

`POST /api/seasons/{seasonId}/ranking-predictions` request body:

```json
{
  "rankings": [
    { "teamId": 1, "predictedRank": 1 },
    { "teamId": 2, "predictedRank": 2 },
    { "teamId": 3, "predictedRank": 3 },
    { "teamId": 4, "predictedRank": 4 }
  ]
}
```

**Rules:**
- All season teams must be included exactly once.
- Ranks must be contiguous from 1 to N.
- Must be submitted before `rankingPredictionLockAt` on the season.

---

### 8. Result (Admin)

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/admin/matches/{matchId}/results` | ADMIN | Publish official match result |
| GET | `/api/admin/matches/{matchId}/results` | ADMIN | View published result for a match |
| POST | `/api/admin/seasons/{seasonId}/final-standings` | ADMIN | Publish final season standings |

`POST /api/admin/matches/{matchId}/results` request body:

```json
{
  "resultItems": [
    {
      "predictionTypeCode": "MATCH_WINNER",
      "resultTeamId": 1
    },
    {
      "predictionTypeCode": "TOSS_WINNER",
      "resultTeamId": 2
    },
    {
      "predictionTypeCode": "PLAYER_OF_MATCH",
      "resultPlayerId": 5
    }
  ]
}
```

**After publishing a match result:**
- Async scoring job runs and compares each user's predictions.
- Scoring events are saved for each correct prediction.
- Leaderboard is recalculated asynchronously.
- All ADMIN users receive an email notification.

`POST /api/admin/seasons/{seasonId}/final-standings` request body:

```json
{
  "standings": [
    { "teamId": 1, "finalRank": 1 },
    { "teamId": 2, "finalRank": 2 },
    { "teamId": 3, "finalRank": 3 },
    { "teamId": 4, "finalRank": 4 }
  ]
}
```

**After publishing final standings:**
- League ranking prediction scores are calculated.
- Final leaderboard is recalculated.

---

### 9. Leaderboard

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| GET | `/api/seasons/{seasonId}/leaderboard` | Authenticated | Get current leaderboard for a season |

Response includes `rank`, `totalPoints`, and `userId` for each entry.

---

### 10. Lookup

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| GET | `/api/lookups/{lookupType}` | Authenticated | Get all active values for a lookup type |

Example lookup types:

```text
MATCH_STATUS
SEASON_STATUS
EMAIL_STATUS
```

Example:

```text
GET /api/lookups/MATCH_STATUS
```

Returns all values such as `MATCH_SCHEDULED`, `MATCH_LOCKED`, `MATCH_COMPLETED`.

---

### 11. Notification (Admin)

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/admin/notifications/bulk` | ADMIN | Queue a custom email to selected users or all users |

`POST /api/admin/notifications/bulk` request body:

```json
{
  "userIds": [1, 2, 3],
  "subject": "Season is starting!",
  "body": "The 2026 season starts this weekend. Submit your predictions now.",
  "eventType": "BULK_ADMIN_MESSAGE"
}
```

If `userIds` is empty or omitted, the notification is sent to **all users**.

Queued emails are stored in `email_notification` and sent by the scheduled job (every 60 seconds by default).

---

### System

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| GET | `/api/system/health` | Public | Application health check |
| GET | `/api/system/info` | Public | Application version info |

---

## Scheduled Jobs

| Job | Schedule | Description |
| --- | --- | --- |
| `sendPending` | Every 60 seconds | Send queued emails via `EmailNotification` table |
| `retryFailed` | Every 5 minutes | Retry emails in FAILED status |
| `sendPredictionReminders` | Every 15 minutes | Find matches locking in next 60 min, queue reminder for users who haven't predicted |

Intervals configurable via `application.properties`:

```properties
app.notification.send-interval-ms=60000
app.notification.retry-interval-ms=300000
app.notification.reminder-check-interval-ms=900000
app.notification.reminder-before-lock-minutes=60
```

---

## Soft Delete

All entities extend `AuditableEntity` which includes a `deleted` flag.

`@SQLRestriction("deleted = false")` is applied at the entity level so soft-deleted records are **never returned by any query** unless specifically overridden.

No records are permanently removed. Admin closing a season is irreversible — the season status becomes `SEASON_CLOSED` and no further writes are allowed.

---

## Pagination

The following list endpoints support optional pagination:

| Endpoint | Pagination Params |
| --- | --- |
| `GET /api/seasons` | `?page=0&size=10&sort=seasonYear,desc` |
| `GET /api/seasons/{seasonId}/matches` | `?page=0&size=10` |

Without the `page` query parameter, the full unsorted list is returned.

