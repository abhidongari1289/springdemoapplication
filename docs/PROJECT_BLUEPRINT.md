# Family League Backend - Project Blueprint

## 1. Purpose

Family League is a backend-only Spring Boot application where family and friends can predict the outcome of an actual sports league.

Users gain points when their predictions match the official result entered by an admin. The platform must support multiple leagues, multiple seasons, historical data, configurable prediction rules, role-based access, email notifications, audit tracking, and future extension without major redesign.

This document explains the full planned architecture, database design, core flows, scoring rules, exception handling, caching, async jobs, and implementation plan.

## 2. Scope

### In Scope

- Backend APIs only.
- Spring Boot REST APIs.
- PostgreSQL database.
- JWT authentication.
- Role-based access control.
- Admin setup APIs.
- User prediction APIs.
- Match-level predictions.
- League/season-level ranking predictions.
- Manual result publishing by admin.
- Backend-only score calculation.
- Async leaderboard recalculation.
- Scheduled email reminders.
- Email logs stored in database.
- Audit fields on data changes.
- Soft delete.
- OpenAPI/Swagger documentation.
- README and supporting project documentation.

### Out Of Scope

- Frontend UI.
- Payment.
- Public social feed.
- Real-time WebSocket updates unless added later.
- Complex fantasy-team style scoring unless added as a future feature.

## 3. Key Domain Understanding

The application should not be designed for only one league or one year.

Use this model:

```text
League = Umbrella competition, for example IPL
Season = One instance of a league, for example IPL 2026
Team = Team master, for example CSK, MI, RCB
Player = Player master, linked to teams/seasons
Match = A scheduled game between two teams in a season
Prediction = User's guess before lock time
Result = Official outcome entered by admin
Score = System-calculated points
Leaderboard = User ranking based on points
```

This allows old and future data such as:

```text
IPL 2020
IPL 2021
IPL 2022
IPL 2026
```

Filtering should work by league, season, year, match status, team, user, and date.

## 4. High-Level Architecture

```text
Client / API Consumer
        |
        v
Spring Boot REST Controllers
        |
        v
DTO Validation
        |
        v
Application Services
        |
        |-- Auth Service
        |-- User/Profile Service
        |-- League/Season Service
        |-- Team/Player Service
        |-- Match Service
        |-- Prediction Service
        |-- Prediction Lock Service
        |-- Result Publishing Service
        |-- Scoring Service
        |-- Leaderboard Service
        |-- Notification Service
        |-- Audit Service
        |
        v
Spring Data JPA Repositories
        |
        v
PostgreSQL
```

Supporting infrastructure:

```text
Spring Security + JWT
Spring Validation
Spring Data JPA / Hibernate
PostgreSQL
Async processing
Scheduled jobs
Email sender
OpenAPI / Swagger
Global exception handling
Logging to console and file
```

## 5. Recommended Package Structure

```text
com.familyleague

common
  audit
  exception
  lookup
  pagination
  response
  mapper

config
security

auth
  controller
  service
  dto

user
  controller
  service
  repository
  entity
  dto

league
season
team
player
match

prediction
  controller
  service
  repository
  entity
  dto

result
scoring
leaderboard
notification
media
scheduler
```

Inside each main module:

```text
controller
service
service.impl
repository
entity
dto.request
dto.response
mapper
```

Rules:

- Controllers handle HTTP only.
- Services hold business logic.
- Repositories handle database access.
- DTOs are used for API request/response.
- Entities are not returned directly from APIs.
- Mappers convert between entities and DTOs.

## 6. Roles And Access Control

### Roles

```text
ADMIN
USER
MODERATOR - optional future role
```

### Access

| Role | Permissions |
| --- | --- |
| ADMIN | Create leagues, seasons, teams, players, matches, publish results, close season, send bulk notifications, maintain master data |
| USER | View seasons, submit predictions, view own predictions, view others' predictions after lock, view leaderboard, update profile |
| MODERATOR | Future role for result verification or limited admin tasks |

### API Protection

```text
/api/auth/**              Public
/api/admin/**             ADMIN only
/api/users/me/**          Authenticated user
/api/seasons/**           Authenticated user
/api/matches/**           Authenticated user
/api/leaderboards/**      Authenticated user
```

Security rules:

- JWT session is required.
- Admin routes must be role protected.
- Users must not edit other users' predictions.
- Closed seasons cannot be amended, even by admin.

## 7. Lookup And Master Data Design

The design should separate:

```text
Transactional data
Master data
Lookup data
Configurable business rules
```

### Lookup Tables

Use lookup tables for controlled status-style values.

Tables:

```text
lookup_types
lookup_values
```

`lookup_types`:

| Column | Purpose |
| --- | --- |
| id | Primary key |
| type_code | Example: MATCH_STATUS |
| type_name | Display name |
| description | Description |
| active | Active flag |
| created_at | Audit |
| updated_at | Audit |
| created_by | Audit |
| updated_by | Audit |
| version | Optimistic locking |
| deleted | Soft delete |

`lookup_values`:

| Column | Purpose |
| --- | --- |
| id | Primary key |
| lookup_key | Unique key, example MATCH_SCHEDULED |
| lookup_type | Example MATCH_STATUS |
| lookup_value | Example SCHEDULED |
| display_name | Example Scheduled |
| description | Description |
| parent_lookup_id | Optional parent |
| sort_order | Ordering |
| active | Active flag |
| created_at | Audit |
| updated_at | Audit |
| created_by | Audit |
| updated_by | Audit |
| version | Optimistic locking |
| deleted | Soft delete |

Example rows:

| lookup_key | lookup_type | lookup_value | display_name | description |
| --- | --- | --- | --- | --- |
| MATCH_SCHEDULED | MATCH_STATUS | SCHEDULED | Scheduled | Match is scheduled |
| MATCH_LOCKED | MATCH_STATUS | LOCKED | Locked | Match prediction window is closed |
| MATCH_COMPLETED | MATCH_STATUS | COMPLETED | Completed | Match result is published |
| SEASON_ACTIVE | SEASON_STATUS | ACTIVE | Active | Season is active |
| SEASON_CLOSED | SEASON_STATUS | CLOSED | Closed | Season is closed and cannot be amended |
| EMAIL_PENDING | EMAIL_STATUS | PENDING | Pending | Email is waiting to be sent |
| EMAIL_SENT | EMAIL_STATUS | SENT | Sent | Email sent successfully |
| EMAIL_FAILED | EMAIL_STATUS | FAILED | Failed | Email sending failed |

### What Should Not Be Generic Lookup

Do not store these as generic lookups:

```text
users
leagues
seasons
teams
players
matches
predictions
results
leaderboards
```

They are main business entities and need proper relational tables.

## 8. Configurable Prediction Design

Prediction behavior should not be hardcoded.

Use:

```text
prediction_types
scoring_rules
lock_rules
```

### prediction_types

| Column | Example |
| --- | --- |
| id | 1 |
| code | MATCH_WINNER |
| name | Match Winner |
| scope | MATCH |
| value_type | TEAM |
| active | true |

Current prediction types:

| Code | Scope | Value Type |
| --- | --- | --- |
| MATCH_WINNER | MATCH | TEAM_OR_TIE |
| TOSS_WINNER | MATCH | TEAM |
| PLAYER_OF_MATCH | MATCH | PLAYER |
| LEAGUE_TEAM_RANK | SEASON | RANK |

Future prediction types can be added:

```text
BEST_BATSMAN
BEST_BOWLER
HIGHEST_SCORE
TOP_4_TEAMS_ANY_ORDER
EXACT_SCORE
MARGIN_OF_WIN
```

### scoring_rules

| Column | Example |
| --- | --- |
| id | 1 |
| prediction_type_id | MATCH_WINNER |
| evaluator_code | EXACT_TEAM_MATCH |
| points | 1 |
| active | true |

Current scoring rules:

| Prediction Type | Evaluator | Points |
| --- | --- | --- |
| MATCH_WINNER | EXACT_TEAM_OR_TIE_MATCH | 1 |
| TOSS_WINNER | EXACT_TEAM_MATCH | 1 |
| PLAYER_OF_MATCH | EXACT_PLAYER_MATCH | 1 |
| LEAGUE_TEAM_RANK | EXACT_RANK_MATCH | 1 |

### lock_rules

| Column | Example |
| --- | --- |
| id | 1 |
| prediction_scope | MATCH |
| prediction_type_id | Optional |
| closes_before_minutes | 60 |
| active | true |

Current lock rules:

| Scope | Lock Rule |
| --- | --- |
| MATCH | 60 minutes before match start |
| SEASON | 240 minutes before first match start |

These values must be configurable so they can change later without code changes.

## 9. Scoring Rules

### Match Prediction Scoring

For each match, current predictions are:

```text
Match winner
Toss winner
Player of the match
```

Each correct prediction gives 1 point.

Example:

| Prediction Type | User Predicted | Actual | Points |
| --- | --- | --- | --- |
| Match winner | CSK | CSK | 1 |
| Toss winner | MI | CSK | 0 |
| Player of match | Dhoni | Dhoni | 1 |

Total for this match:

```text
2 points
```

### Tie Handling

Ties count as official results.

The match result should support:

```text
TEAM_A_WIN
TEAM_B_WIN
TIE
NO_RESULT
```

If the prediction type allows tie and the user predicted tie, then:

```text
Predicted tie + Actual tie = 1 point
```

### Final League Ranking Scoring

Users predict the full final team ranking from 1 to N, where N is the number of teams in the season.

Scoring is exact-position based:

```text
Each team whose predicted rank exactly matches the official final rank earns 1 point.
```

Example:

| Rank | User Prediction | Actual Result | Points |
| --- | --- | --- | --- |
| 1 | CSK | MI | 0 |
| 2 | MI | CSK | 0 |
| 3 | RCB | RCB | 1 |
| 4 | KKR | KKR | 1 |

If a season has 10 teams:

```text
Maximum league ranking score = 10 points
```

This is better than giving only 1 point for the full ranking because it is fairer and matches the requirement:

```text
One prediction adds one point.
```

Each rank entry is treated as one prediction.

## 10. Prediction Lock Rules

Prediction locks must be exact and backend enforced.

### Match Lock

If match starts at:

```text
6:00 PM
```

And match lock rule is:

```text
60 minutes before start
```

Then lock time is:

```text
5:00 PM
```

Behavior:

```text
4:59:59 PM = allow submit/update
5:00:00 PM = reject submit/update
```

### Season Ranking Lock

League/season ranking predictions close before the first match.

If first match starts at:

```text
April 25, 2026 6:00 PM
```

And season lock rule is:

```text
240 minutes before first match
```

Then season ranking lock time is:

```text
April 25, 2026 2:00 PM
```

### Lock Enforcement

Lock should be enforced in three layers:

```text
1. API/service layer check
2. Database-level protection where practical
3. Scheduled job to update visible status
```

Important:

- Do not depend only on scheduler.
- Even if scheduler is late, API must reject after lock time.
- Even if user keeps a page open, backend must reject after lock time.
- Users can view others' predictions only after the lock time.

## 11. Core Database Tables

### Security And User

```text
users
roles
user_roles
permissions
role_permissions
user_profiles
```

### League Setup

```text
leagues
seasons
teams
season_teams
players
team_players
matches
```

### Master And Config

```text
lookup_types
lookup_values
prediction_types
scoring_rules
lock_rules
notification_event_types
email_templates
```

### Predictions

```text
match_predictions
match_prediction_items
league_ranking_predictions
league_ranking_prediction_entries
```

### Results

```text
match_results
match_result_items
season_final_standings
```

### Scoring And Leaderboard

```text
scoring_events
leaderboards
leaderboard_entries
```

### Notifications, Jobs, Media, Audit

```text
email_notifications
job_executions
media_assets
audit_logs
```

## 12. Important Table Notes

### leagues

Stores the umbrella competition.

```text
id
league_code
league_name
description
active
audit fields
```

Example:

```text
IPL
World Cup
Family Premier League
```

### seasons

Stores a year/edition of a league.

```text
id
league_id
season_code
season_name
season_year
start_date
end_date
status_lookup_id
ranking_prediction_lock_at
closed_at
audit fields
```

Example:

```text
IPL_2026
IPL 2026
2026
```

### teams

Team is independent of a season.

```text
id
team_code
team_name
logo_media_id
active
audit fields
```

### season_teams

Links teams to seasons.

```text
id
season_id
team_id
seed_number
active
audit fields
```

### matches

```text
id
season_id
match_number
team_a_id
team_b_id
venue
start_time
prediction_lock_at
status_lookup_id
audit fields
```

### match_predictions

One row per user per match.

```text
id
match_id
user_id
submitted_at
updated_at
locked_at
audit fields
```

### match_prediction_items

Stores each prediction type separately.

```text
id
match_prediction_id
prediction_type_id
predicted_team_id
predicted_player_id
predicted_value
audit fields
```

This allows future prediction types without changing table structure.

### league_ranking_predictions

One row per user per season.

```text
id
season_id
user_id
submitted_at
updated_at
audit fields
```

### league_ranking_prediction_entries

Stores each team rank prediction.

```text
id
league_ranking_prediction_id
team_id
predicted_rank
audit fields
```

### season_final_standings

Official final ranking entered by admin.

```text
id
season_id
team_id
final_rank
published_by
published_at
audit fields
```

### scoring_events

Stores calculated scoring details.

```text
id
season_id
match_id
user_id
prediction_type_id
source_prediction_id
points_awarded
reason
calculated_at
audit fields
```

Points are never accepted directly from API.

### leaderboards

```text
id
season_id
calculated_at
calculation_status
audit fields
```

### leaderboard_entries

```text
id
leaderboard_id
user_id
total_points
rank
audit fields
```

### email_notifications

Every email must be stored.

```text
id
recipient_user_id
recipient_email
event_type
subject
body
status
retry_count
error_message
sent_at
created_at
updated_at
```

### media_assets

Used for profile pictures, team logos, player photos, and future media.

```text
id
owner_type
owner_id
file_name
file_url
content_type
file_size
uploaded_by
created_at
deleted
```

Media scope:

```text
User profile picture = in scope
Team logo = good to have
Player photo = good to have
League/season banner = optional
```

## 13. Common Audit Fields

Most tables should include:

```text
id
created_at
created_by
updated_at
updated_by
deleted
deleted_at
version
```

Use:

```text
@CreatedDate
@LastModifiedDate
@CreatedBy
@LastModifiedBy
@Version
```

No records should be permanently deleted unless a decision is documented in the decision log.

## 14. Main Workflows

### Admin Setup Flow

```text
Admin logs in
Admin creates league
Admin creates season
Admin adds teams to season
Admin adds players
Admin creates match schedule
System calculates match prediction lock time
System calculates season ranking lock time from first match
Users can now submit predictions
```

### Match Prediction Flow

```text
User logs in
User views active season matches
User submits prediction before lock time
System validates user, match, season, prediction type, and lock time
System saves prediction
User may update prediction until lock time
After lock time no create/update is allowed
After lock time users can view others' predictions
```

### League Ranking Prediction Flow

```text
User logs in
User selects active season
User predicts full ranking from 1 to N
System validates every season team is included once
System validates no duplicate ranks
System validates lock time
System saves ranking prediction
Ranking prediction closes 4 hours before first match by default
```

### Result Publishing Flow

```text
Admin publishes match result
System saves official result
System starts async scoring job
Scoring service compares predictions with result
Scoring events are created
Leaderboard is recalculated
Admin receives email notification
Users can view updated leaderboard
```

### Season Closing Flow

```text
Admin publishes final season standings
System calculates league ranking prediction scores
Final leaderboard is recalculated
Admin verifies results
Admin closes season
Closed season remains readable
No one can amend closed season, including admin
```

## 15. Async And Batch Processing

Use async/batch style for long-running or repeated work.

### Async Jobs

```text
Leaderboard recalculation after result publishing
Season final scoring after final standings publish
Admin result update notification
Bulk communication email processing
```

### Scheduled Jobs

```text
Find matches closing soon and remind users who have not predicted
Retry failed emails
Mark matches/seasons as locked for status visibility
Optional daily summary/report job
```

Use:

```text
@Async
@Scheduled
```

Track job execution:

```text
job_executions
```

Fields:

```text
job_name
status
started_at
ended_at
error_message
triggered_by
```

## 16. Seed Data Strategy

For the first working version, initial data should be seeded after tables are created. This lets the application flow be tested quickly without manually calling every admin setup API.

APIs will still be built for admin operations, but seed data will provide a ready local setup.

### What Should Be Seeded Always

These are reference/master/config records and should be inserted automatically in local/dev startup if missing:

```text
roles
lookup_types
lookup_values
prediction_types
scoring_rules
lock_rules
notification_event_types
email_templates
```

Examples:

```text
ADMIN role
USER role
MATCH_STATUS lookup
SEASON_STATUS lookup
EMAIL_STATUS lookup
MATCH_WINNER prediction type
TOSS_WINNER prediction type
PLAYER_OF_MATCH prediction type
LEAGUE_TEAM_RANK prediction type
1 point scoring rules
60 minute match lock rule
240 minute season ranking lock rule
```

### What Can Be Seeded For Demo Flow

These are business/demo records. They are useful during development and assignment demo, but should be clearly marked as sample data:

```text
leagues
seasons
teams
season_teams
players
team_players
matches
sample users
```

Example demo setup:

```text
League: Family Premier League
Season: Family Premier League 2026
Teams: Team Alpha, Team Bravo, Team Charlie, Team Delta
Players: sample players per team
Matches: scheduled matches between teams
```

### Seed Rules

Seed logic must be idempotent:

```text
Rerunning the application should not duplicate rows.
Seed records should be checked by stable code/key before insert.
Seeded sample users should not use real personal data.
Seeded passwords should be documented only for local/demo use.
```

Implementation options:

```text
CommandLineRunner or ApplicationRunner for seed logic
Seeder service per module
Profile-controlled demo data seeding
```

Recommended structure:

```text
seed
  MasterDataSeeder
  DemoDataSeeder
```

Decision:

```text
Use application seeders for now instead of database migration tooling. This keeps the current assignment setup simple while still making master data repeatable and controlled.
```

## 17. Email Notification Design

Email events:

```text
MATCH_PREDICTION_REMINDER
RESULT_PUBLISHED_ADMIN_ALERT
LEADERBOARD_RECALCULATED
BULK_ADMIN_MESSAGE
SEASON_CLOSED
EMAIL_RETRY_FAILED
```

Rules:

- Users should receive reminders before match prediction closes if they have not predicted.
- Admin should receive alerts when results are updated.
- Admin should be able to send bulk communication to selected users and event types.
- Every email attempt should be stored in the database.
- Failed emails should be retryable.

## 18. Exception Handling

Use one global exception handler:

```text
common.exception.GlobalExceptionHandler
```

Every API error should return a consistent response.

Example:

```json
{
  "timestamp": "2026-04-25T10:30:00Z",
  "traceId": "abc-123",
  "status": 400,
  "errorCode": "PREDICTION_LOCKED",
  "message": "Prediction window is closed for this match.",
  "path": "/api/matches/10/predictions",
  "details": []
}
```

For unknown errors:

```json
{
  "timestamp": "2026-04-25T10:30:00Z",
  "traceId": "abc-123",
  "status": 500,
  "errorCode": "INTERNAL_SERVER_ERROR",
  "message": "Something went wrong. Please contact support with the traceId.",
  "path": "/api/matches/10/predictions",
  "details": []
}
```

### Logging Rule

Do not expose raw SQL/database errors to normal users in production.

Log full technical details internally:

```text
traceId
userId
request path
exception class
constraint name
SQL message
stack trace
```

In local/dev profile, optional debug details can be returned:

```json
{
  "debugMessage": "null value in column team_id violates not-null constraint"
}
```

Handle:

```text
ValidationException
ResourceNotFoundException
DuplicateResourceException
PredictionLockedException
UnauthorizedException
ForbiddenException
DataIntegrityViolationException
ConstraintViolationException
MethodArgumentNotValidException
InternalServerException
```

## 19. DTO And API Response Design

Never expose JPA entities directly.

Use request and response DTOs:

```text
CreateLeagueRequest
LeagueResponse
CreateSeasonRequest
SeasonResponse
CreateMatchRequest
MatchResponse
SubmitMatchPredictionRequest
MatchPredictionResponse
SubmitLeagueRankingPredictionRequest
LeaderboardResponse
```

Common success response:

```json
{
  "success": true,
  "message": "Prediction submitted successfully",
  "data": {}
}
```

Common paginated response:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 100,
  "totalPages": 5
}
```

APIs that list data should support pagination, search, and sort where useful.

## 20. Important API List

### Auth

```text
POST /api/auth/register
POST /api/auth/login
```

### User / Profile

```text
GET  /api/me
PUT  /api/me
```

### Admin Setup

```text
POST /api/admin/leagues
GET  /api/admin/leagues
GET  /api/admin/leagues/{id}
POST /api/admin/seasons
PUT  /api/admin/seasons/{id}/close
POST /api/admin/teams
GET  /api/admin/teams
POST /api/admin/seasons/{seasonId}/teams
POST /api/admin/seasons/{seasonId}/matches
POST /api/admin/players
GET  /api/admin/players
POST /api/admin/seasons/{seasonId}/teams/{teamId}/players
```

### Season / Match (Authenticated)

```text
GET /api/seasons                            (supports ?page=0&size=10&sort=seasonYear,desc)
GET /api/seasons/{id}
GET /api/seasons/{seasonId}/teams
GET /api/seasons/{seasonId}/teams/{teamId}/players
GET /api/seasons/{seasonId}/matches         (supports ?page=0&size=10)
GET /api/matches/{id}
```

### Predictions

```text
POST /api/matches/{matchId}/predictions
GET  /api/matches/{matchId}/predictions/me
GET  /api/matches/{matchId}/predictions        (others' visible only after lock)
POST /api/seasons/{seasonId}/ranking-predictions
GET  /api/seasons/{seasonId}/ranking-predictions/me
```

### Results (Admin)

```text
POST /api/admin/matches/{matchId}/results
GET  /api/admin/matches/{matchId}/results
POST /api/admin/seasons/{seasonId}/final-standings
```

### Leaderboard

```text
GET /api/seasons/{seasonId}/leaderboard
```

### Lookup / Master Data

```text
GET /api/lookups/{lookupType}
```

### Notifications (Admin)

```text
POST /api/admin/notifications/bulk
```

### System

```text
GET /api/system/health
GET /api/system/info
```

## 21. Caching Strategy

Caching is good to have, not required for MVP.

Safe cache candidates:

```text
lookup values
prediction types
scoring rules
lock rules
season teams
published leaderboard
```

Do not cache:

```text
user prediction submission decisions
JWT-sensitive authorization state
admin result publishing commands
unlocked private predictions
```

Eviction rules:

```text
Evict leaderboard cache when result is published
Evict leaderboard cache when final standings are published
Evict lookup cache when admin changes lookup
Evict rules cache when admin changes scoring or lock rules
Evict season/team cache when admin changes season setup
```

## 22. Testing Strategy

### Unit Tests

```text
Prediction lock calculation
Match prediction scoring
League ranking scoring
Leaderboard rank allocation
Exception handler response mapping
```

### Integration Tests

```text
Auth login
Admin creates match
User submits prediction before lock
User cannot submit prediction after lock
Admin publishes result
Scoring event created
Leaderboard updated
```

### E2E API Flow

```text
1. Register/login admin
2. Create league
3. Create season
4. Add teams
5. Add players
6. Create match
7. Register/login user
8. Submit match prediction
9. Submit league ranking prediction
10. Admin publishes match result
11. System calculates score
12. Verify leaderboard
13. Admin publishes final standings
14. System calculates final ranking score
15. Admin closes season
16. Verify closed season cannot be amended
```

## 23. Decision Log Items To Capture

The project should have a decision log with entries like:

```text
PostgreSQL chosen because the domain is relational and needs strong constraints.
JWT chosen for stateless backend authentication.
League and Season are separated to support multiple years of the same league.
Soft delete used for auditability and recovery.
Scoring rules are config-driven to support future prediction types.
Prediction locks are time-based and enforced by backend even if scheduler is delayed.
Leaderboard recalculation is async so result publishing API stays fast.
Email attempts are stored to support audit and retries.
Caching is limited to safe read/reference data with explicit eviction.
Initial master/demo data is seeded through application seeders while migration tooling is out of scope for the current build.
```

## 24. Submission Documentation

The repo should contain:

```text
README.md
docs/PROJECT_BLUEPRINT.md
docs/API.md
docs/DATA_MODEL.md
docs/SCORING_RULES.md
docs/DECISION_LOG.md
docs/AI_PROMPTS.md
```

README should explain:

```text
Project purpose
Tech stack
How to run locally
Database setup
Default users/roles
API documentation link
Test command
Important assumptions
```

AI prompts document should clearly mention:

```text
AI tool used
Prompt text
How the prompt helped
What was accepted or changed
```

## 25. Implementation Priority Plan

### Phase 1 - Foundation ✅ COMPLETE

```text
1. Rename base package to com.familyleague
2. Add Spring Boot dependencies (springdoc-openapi, jjwt, PostgreSQL)
3. Configure PostgreSQL (jdbc:postgresql://localhost:5432/familyleague)
4. Add common ApiResponse and GlobalExceptionHandler
5. Add AuditableEntity base with @SQLRestriction("deleted = false")
6. Add logback-spring.xml for rolling file + console logging
```

### Phase 2 - Security ✅ COMPLETE

```text
1. Create AppUser, Role, user_role entities
2. BCryptPasswordEncoder for password hashing
3. JWT generation and validation with jjwt 0.12.6
4. Spring Security 6 stateless filter chain
5. POST /api/auth/register and POST /api/auth/login
6. @PreAuthorize guards on all admin endpoints
```

### Phase 3 - League Setup ✅ COMPLETE

```text
1. League, Season, Team, Player entities (singular table names)
2. SeasonTeam and TeamPlayer junction entities
3. ApplicationDataSeeder for roles, lookup types/values, prediction types, scoring rules, lock rules
4. Demo seed: FPL 2026 league, season, 4 teams, 5 players each, 2 matches
5. League, Season, Team, Player, Match CRUD APIs
6. Season close endpoint (irreversible)
```

### Phase 4 - Prediction Engine ✅ COMPLETE

```text
1. MatchPrediction + MatchPredictionItem entities
2. LeagueRankingPrediction + LeagueRankingPredictionEntry entities
3. Submit/update match prediction with full lock and team/player validation
4. Submit/update league ranking prediction with contiguous rank and lock validation
5. Prediction lock enforced at service layer regardless of scheduler state
6. GET own prediction, GET all after lock
```

### Phase 5 - Result And Scoring ✅ COMPLETE

```text
1. MatchResult + MatchResultItem entities
2. SeasonFinalStanding entity
3. ScoringEvent entity
4. Leaderboard + LeaderboardEntry entities
5. Admin publishes match result with team/player validation
6. Async scoring job (EXACT_TEAM_MATCH, EXACT_PLAYER_MATCH, EXACT_RANK_MATCH evaluators)
7. Leaderboard recalculated asynchronously after each result publish
8. Admin publishes final standings — league ranking scores added
9. Closed season cannot be amended
```

### Phase 6 - Notifications And Schedulers ✅ COMPLETE

```text
1. EmailNotification + JobExecution entities
2. NotificationService queues emails in database
3. Scheduler sends pending emails every 60 seconds
4. Scheduler retries failed emails every 5 minutes
5. Result publish triggers ADMIN email notification (RESULT_PUBLISHED_ADMIN_ALERT)
6. PredictionReminderScheduler — every 15 minutes finds matches locking within 60 minutes,
   queues MATCH_PREDICTION_REMINDER for users who have not yet predicted
```

### Phase 7 - Gap Items ✅ COMPLETE

```text
1. Swagger JWT bearer scheme — global SecurityRequirement + bearerAuth SecurityScheme
2. All controllers tagged with ordered group names for Swagger navigation
3. @Operation annotations on key endpoints
4. Rolling file logging via logback-spring.xml
5. @SQLRestriction("deleted = false") on AuditableEntity — all queries auto-filter soft-deleted
6. Optional pagination on GET /api/seasons and GET /api/seasons/{id}/matches
7. GET /api/me and PUT /api/me (user profile API)
8. POST /api/admin/notifications/bulk (admin bulk notify with optional user list)
9. Validation gap fixes: team-in-season, player-in-season, contiguous rank check,
   no duplicate predictionTypeCodes, season-not-closed on all write paths
```
```

### Phase 6 - Notifications

```text
1. Store email notification records
2. Add scheduled prediction reminders
3. Add admin result update alerts
4. Add failed email retry job
5. Add admin bulk communication
```

### Phase 7 - Polish

```text
1. Add OpenAPI/Swagger
2. Add API docs
3. Add data model docs
4. Add decision log
5. Add AI prompts document
6. Add unit/integration tests
7. Verify app starts from clean clone
```

## 26. Top-Rank Quality Checklist

The project should show:

```text
Clean architecture
No hardcoded business rules
JWT authentication
Role-based authorization
DTO-based APIs
Consistent error responses
Detailed internal logging
PostgreSQL relational design
Soft delete
Audit fields
Prediction locks
Async scoring
Scheduled notifications
Email audit trail
OpenAPI docs
Pagination/search/sort where needed
Good README
Decision log
AI prompts documentation
Unit and integration tests
```

## 27. Final Architecture Principle

Build only the required assignment scope now, but design the foundation so these can be added later without redesign:

```text
new prediction types
new scoring rules
new lock durations
new statuses
new roles
new email events
new media types
new seasons and historical years
new leaderboard rules
```

This is the correct balance:

```text
Current scope is completed clearly.
Future scope is supported cleanly.
The backend looks professional and extensible.
```
