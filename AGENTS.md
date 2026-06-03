# AGENTS.md

## Cursor Cloud specific instructions

Spring Boot 3.4 + Java 21 + Maven backend for loom/fabric production tracking.

### Services

| Service | Required | How to run |
|---------|----------|------------|
| Skytex API (Spring Boot) | Yes | `mvn spring-boot:run -Dspring-boot.run.profiles=local` |
| PostgreSQL (Supabase) | Yes (production) | Set `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` |
| H2 in-memory DB | Local demo only | Activated via `local` Spring profile |

### Common commands

- **Install deps / compile**: `mvn compile`
- **Tests**: `mvn test`
- **Run (local demo)**: `mvn spring-boot:run -Dspring-boot.run.profiles=local`
- **Run (Supabase)**: `mvn spring-boot:run` with PostgreSQL env vars set

### API smoke test

```bash
curl -s http://localhost:8080/api/rolls/ROLL-001
```

Sample roll `ROLL-001` is seeded in the `local` profile only.

### Notes

- Default profile expects an existing PostgreSQL schema (`ddl-auto: validate` — no schema changes).
- JSON responses use snake_case (`roll_id`, `job_id`, etc.).
- Phase 1 endpoint only: `GET /api/rolls/{rollId}`.
