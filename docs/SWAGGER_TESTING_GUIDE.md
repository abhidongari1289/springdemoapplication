# Swagger Testing Guide — Step by Step

This guide walks through every major API from both the **Admin** and **User** perspective using Swagger UI at `http://localhost:8080/swagger-ui.html`.

---

## Prerequisites

1. Application is running (Run `FamilyLeagueApplication` from STS or `./mvnw spring-boot:run`).
2. PostgreSQL is running at `localhost:5432/familyleague`.
3. Open `http://localhost:8080/swagger-ui.html` in your browser.

On first startup the seeder runs and creates:
- Roles, lookup values, prediction types, scoring rules, lock rules
- Demo league, season, teams, players, matches, and sample users

---

## Part A — Admin Flow

### A1. Login as Admin

1. Expand **"1. Authentication"** in Swagger UI.
2. Click `POST /api/auth/login` → **Try it out**.
3. Enter:
   ```json
   {
     "email": "admin@familyleague.local",
     "password": "admin1234"
   }
   ```
4. Click **Execute**.
5. Copy the `token` value from the response (the long string, not the `"token":` key).
6. Click **Authorize** (top-right 🔓 icon).
7. Paste the token → **Authorize** → **Close**.

You are now authenticated as ADMIN.

---

### A2. View System Health (Optional Sanity Check)

1. Expand **"System"**.
2. `GET /api/system/health` → **Try it out** → **Execute**.
3. Should return `{"status": "UP"}`.

---

### A3. Create a League

1. Expand **"2. League (Admin)"**.
2. `POST /api/admin/leagues` → **Try it out**.
3. Enter:
   ```json
   {
     "leagueCode": "TEST_LEAGUE",
     "leagueName": "Test League",
     "description": "Test league for Swagger demo"
   }
   ```
4. Execute. Note the `id` in the response (e.g., `1`).

> Note: The seeder already created `FPL` (Family Premier League) with `id: 1`. You can skip this step and use league `id: 1`.

---

### A4. Create a Season

1. Expand **"3. Season (Admin + User)"**.
2. `POST /api/admin/seasons` → **Try it out**.
3. Enter (use your league `id`):
   ```json
   {
     "leagueId": 1,
     "seasonCode": "FPL_2026",
     "seasonName": "Family Premier League 2026",
     "seasonYear": 2026,
     "startDate": "2026-05-01",
     "endDate": "2026-05-31"
   }
   ```
4. Execute. Note the `id` (e.g., `1`). The season status is `SEASON_ACTIVE`.

> Note: Seeder already created FPL 2026 with `id: 1`. You can skip and use season `id: 1`.

---

### A5. List Seasons (With Pagination)

1. `GET /api/seasons` → **Try it out**.
2. Enter `page = 0`, `size = 5`, `sort = seasonYear,desc`.
3. Execute. Returns paginated list.
4. Or leave all blank → Execute for full list.

---

### A6. Create Teams

1. Expand **"4. Team (Admin + User)"**.
2. `POST /api/admin/teams` → **Try it out**.
3. Enter:
   ```json
   {
     "teamCode": "ALPHA",
     "teamName": "Team Alpha"
   }
   ```
4. Execute. Note `id`.

Repeat for more teams. Seeder creates `ALPHA`, `BRAVO`, `CHARLIE`, `DELTA`.

---

### A7. Register Teams into the Season

1. `POST /api/admin/seasons/{seasonId}/teams` → **Try it out**.
2. Set `seasonId = 1`.
3. Enter:
   ```json
   {
     "teamId": 1,
     "seedNumber": 1
   }
   ```
4. Execute. Repeat for each team.

> Seeder already registers 4 teams into season 1. Skip if using seed data.

---

### A8. Create Players

1. Expand **"5. Player (Admin + User)"**.
2. `POST /api/admin/players` → **Try it out**.
3. Enter:
   ```json
   {
     "playerCode": "P001",
     "playerName": "Player One"
   }
   ```
4. Execute. Note `id`.

---

### A9. Add Player to a Team in a Season

1. `POST /api/admin/seasons/{seasonId}/teams/{teamId}/players` → **Try it out**.
2. Set `seasonId = 1`, `teamId = 1`.
3. Enter:
   ```json
   {
     "playerId": 1
   }
   ```
4. Execute.

> Seeder adds 5 players per team. Skip if using seed data.

---

### A10. Schedule a Match

1. Expand **"6. Match (Admin + User)"**.
2. `POST /api/admin/seasons/{seasonId}/matches` → **Try it out**.
3. Set `seasonId = 1`.
4. Enter (use a future `startTime`):
   ```json
   {
     "matchNumber": 10,
     "teamAId": 1,
     "teamBId": 2,
     "venue": "Test Ground",
     "startTime": "2099-12-31T14:00:00Z",
     "predictionLockOffsetMinutes": 60
   }
   ```
5. Execute. Note the `id`. `predictionLockAt` = `startTime - 60 min`.

> Seeder creates 2 matches already. Use `id: 1` or `id: 2` for next steps.

---

### A11. List Matches for a Season

1. `GET /api/seasons/{seasonId}/matches` → **Try it out**.
2. Set `seasonId = 1`.
3. Execute. Or add `page = 0`, `size = 5` for paginated result.

---

### A12. Publish Match Result (After Match Completes)

1. Expand **"8. Result (Admin)"**.
2. `POST /api/admin/matches/{matchId}/results` → **Try it out**.
3. Set `matchId = 1` (seeded match).
4. Enter:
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
         "resultPlayerId": 1
       }
     ]
   }
   ```
5. Execute.

After this:
- Scoring job runs asynchronously.
- Leaderboard is recalculated.
- All ADMIN users receive an email notification (stored in `email_notification` table).

---

### A13. Publish Final Season Standings

1. `POST /api/admin/seasons/{seasonId}/final-standings` → **Try it out**.
2. Set `seasonId = 1`.
3. Enter (include all teams in the season, each with a unique rank):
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
4. Execute.

League ranking prediction scores are added to the leaderboard.

---

### A14. Close the Season

1. Expand **"3. Season (Admin + User)"**.
2. `PUT /api/admin/seasons/{id}/close` → **Try it out**.
3. Set `id = 1`.
4. Execute.

After closing:
- No further predictions, results, or standings can be submitted.
- Season status becomes `SEASON_CLOSED`.
- Data remains readable.

---

### A15. Send Bulk Notification

1. Expand **"11. Notification (Admin)"**.
2. `POST /api/admin/notifications/bulk` → **Try it out**.
3. Enter:
   ```json
   {
     "userIds": [],
     "subject": "Season Update",
     "body": "The 2026 season has concluded. Check the leaderboard!",
     "eventType": "BULK_ADMIN_MESSAGE"
   }
   ```
4. Execute. Empty `userIds` sends to all users.

---

## Part B — User Flow

### B1. Register a New User

1. Expand **"1. Authentication"**.
2. `POST /api/auth/register` → **Try it out**.
3. Enter:
   ```json
   {
     "email": "alice@example.com",
     "password": "alice1234",
     "displayName": "Alice"
   }
   ```
4. Execute.

---

### B2. Login as User

1. `POST /api/auth/login` → **Try it out**.
2. Enter:
   ```json
   {
     "email": "user@familyleague.local",
     "password": "user1234"
   }
   ```
   (or use the new account you just registered)
3. Execute. Copy the `token`.
4. Click **Authorize** (top-right). Paste token → **Authorize** → **Close**.

You are now authenticated as USER.

---

### B3. View and Update Your Profile

1. Expand **"0. My Profile"**.
2. `GET /api/me` → **Try it out** → **Execute**.
   - Returns your `email`, `displayName`, `avatarName`.
3. `PUT /api/me` → **Try it out**.
4. Enter:
   ```json
   {
     "displayName": "Alice Smith",
     "avatarName": "avatar_02"
   }
   ```
5. Execute.

---

### B4. Browse Seasons

1. Expand **"3. Season (Admin + User)"**.
2. `GET /api/seasons` → **Try it out** → **Execute**.
   - Lists all active seasons.
3. `GET /api/seasons/{id}` → **Try it out** → set `id = 1` → **Execute**.

---

### B5. Browse Teams and Players in a Season

1. Expand **"4. Team (Admin + User)"**.
2. `GET /api/seasons/{seasonId}/teams` → **Try it out** → set `seasonId = 1` → **Execute**.

3. Expand **"5. Player (Admin + User)"**.
4. `GET /api/seasons/{seasonId}/teams/{teamId}/players` → **Try it out**.
5. Set `seasonId = 1`, `teamId = 1` → **Execute**.
   - Take note of player `id` values. You'll need them for PLAYER_OF_MATCH predictions.

---

### B6. Browse Matches in a Season

1. Expand **"6. Match (Admin + User)"**.
2. `GET /api/seasons/{seasonId}/matches` → **Try it out** → set `seasonId = 1` → **Execute**.
   - Note match `id`, `predictionLockAt`, `teamAId`, `teamBId`.

For predictions to work, the match `predictionLockAt` must be in the **future**.
The seeder creates matches with far-future start times so predictions are always open.

---

### B7. Submit a Match Prediction

1. Expand **"7. Prediction"**.
2. `POST /api/matches/{matchId}/predictions` → **Try it out**.
3. Set `matchId = 1`.
4. Enter (use team IDs from the match, and a player ID from one of those teams):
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
         "predictedPlayerId": 1
       }
     ]
   }
   ```
5. Execute.

**What happens if you get an error:**

| Error | Cause |
| --- | --- |
| `PREDICTION_LOCKED` | `predictionLockAt` has passed. Use a match with a future lock time. |
| `INVALID_TEAM` | `predictedTeamId` is not teamA or teamB of this match. |
| `INVALID_PLAYER` | Player is not in teamA or teamB squad for this season. |
| `SEASON_CLOSED` | Season is closed. No more predictions allowed. |
| `DUPLICATE_PREDICTION_TYPE` | You submitted the same `predictionTypeCode` twice. |

You can re-submit before lock time — it is an upsert and replaces the previous prediction.

---

### B8. View Your Prediction

1. `GET /api/matches/{matchId}/predictions/me` → **Try it out**.
2. Set `matchId = 1` → **Execute**.
3. Returns your saved prediction items.

---

### B9. View All Users' Predictions (After Lock)

1. `GET /api/matches/{matchId}/predictions` → **Try it out**.
2. Set `matchId = 1` → **Execute**.
3. Returns all users' predictions **only if** `predictionLockAt` has passed.
   If the lock time is still in the future, this returns an empty list or error.

---

### B10. Submit League Ranking Prediction

1. `POST /api/seasons/{seasonId}/ranking-predictions` → **Try it out**.
2. Set `seasonId = 1`.
3. Enter (every team in the season, each with a unique rank):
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
4. Execute.

**Rules enforced:**
- All season teams must appear exactly once.
- Ranks must be 1 to N with no gaps.
- Must be before the season's `rankingPredictionLockAt`.

---

### B11. View Your League Ranking Prediction

1. `GET /api/seasons/{seasonId}/ranking-predictions/me` → **Try it out**.
2. Set `seasonId = 1` → **Execute**.

---

### B12. View Leaderboard

1. Expand **"9. Leaderboard"**.
2. `GET /api/seasons/{seasonId}/leaderboard` → **Try it out**.
3. Set `seasonId = 1` → **Execute**.
4. Returns user rankings by total points.

The leaderboard updates each time admin publishes a match result or final standings.

---

### B13. View Lookup Values

1. Expand **"10. Lookup"**.
2. `GET /api/lookups/{lookupType}` → **Try it out**.
3. Enter `lookupType = MATCH_STATUS` → **Execute**.
   - Returns `MATCH_SCHEDULED`, `MATCH_LOCKED`, `MATCH_COMPLETED`.
4. Try `SEASON_STATUS` to see `SEASON_ACTIVE`, `SEASON_CLOSED`.

---

## Common Mistakes and Fixes

| Mistake | Fix |
| --- | --- |
| `401 Unauthorized` on all requests | Click Authorize and paste the JWT token again |
| `403 Forbidden` on admin endpoint | Log in as `admin@familyleague.local` not as a user |
| `PREDICTION_LOCKED` | The seeder creates matches far in the future. Use those match IDs |
| Player not accepted in prediction | Get player IDs from `GET /api/seasons/1/teams/{teamId}/players` first |
| Ranking prediction fails | Make sure you include all 4 seeded teams and use ranks 1, 2, 3, 4 exactly |
| Result publish fails | Result player must be in one of the match's teams |
| Season already closed | Create a new season to test writes |
