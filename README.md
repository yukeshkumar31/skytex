# skytex

Loom and fabric production tracking system (Spring Boot + PostgreSQL).

## Phase 1: Get Roll by ID

Barcode scan API to fetch roll details by `roll_id`.

### Run locally (H2 demo database)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Run against Supabase PostgreSQL

Set environment variables and start without the `local` profile:

```bash
export DATABASE_URL="jdbc:postgresql://db.<project>.supabase.co:5432/postgres?sslmode=require"
export DATABASE_USERNAME="postgres"
export DATABASE_PASSWORD="<your-password>"
mvn spring-boot:run
```

### API

**GET** `/api/rolls/{rollId}`

Example:

```bash
curl -s http://localhost:8080/api/rolls/ROLL-001 | jq
```

Response (200):

```json
{
  "roll_id": "ROLL-001",
  "job_id": 101,
  "meters": 125.50,
  "status": "PRODUCED"
}
```

Not found (404): empty body.

### Project structure

```
com.skytex
├── controller   → RollController
├── service      → RollService
├── repository   → RollRepository
└── entity       → Roll
```

### Tests

```bash
mvn test
```
