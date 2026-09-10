# skytex — Loom / fabric production API

Spring Boot backend for Sky Textile mill operations (job-work weaving).

**Stack:** Spring Boot 3.4, Java 21, JPA, H2 (`local`) / PostgreSQL  
**Local run:** `./podman-run.sh` or `mvn spring-boot:run -Dspring-boot.run.profiles=local`  
**Author:** Yukesh

JSON uses **snake_case**. IDs are sequential (`ROLL-xxx`, `PAAVU-xxx`, `DC-xxx`).

## Core mill loop

Customer yarn + design (**paavu**) → mount on **loom** → weave **rolls** → first-piece warp/weft check → batch **delivery challan** by design.

## Completed

- [x] Roll CRUD: sequential IDs, create from loaded loom/paavu, status update
- [x] Catalog: looms, designs, customers, loadable paavus, next roll id, cloth images
- [x] Paavu APIs: create, list, detail, yarn receipts, floor status patch
- [x] Loom APIs: list, create/add loom, load, unload
- [x] Cloth image upload + serve (`/api/cloth-images`, `/api/uploads/...`)
- [x] Delivery challans: multi-roll create, group by design (count + meters)
- [x] Activity logs + in-memory application logs
- [x] First-piece flag and required design confirmation on first roll
- [x] CORS for local Vite/Podman ports; Podman Dockerfile + compose
- [x] Local H2 schema/seed for mill demo data
- [x] Customer CRUD endpoints
- [x] Billing schema foundation (cuts, bills, bank accounts, payments)
- [x] Paavu damage/cut-off API and meters summary (produced − cut = billable)
- [x] Multi-paavu bill create / issue / owner sign API
- [x] Customer approved meters on bill
- [x] Bank accounts and payment reconcile
- [x] Weaver master, shift attendance, and salary run APIs
- [x] Employees CRUD with roles and weekly salary from attendance

## Task list (next)

- [ ] First-piece reject / remake API
- [ ] Challan PDF / print payload
- [ ] Salary deductions and payslip export
- [ ] Yarn inventory aggregates
- [ ] **Auth / RBAC:** login; workforce roles; fine-grained module permissions; actor audit on sensitive writes
- [ ] **Security baseline:** session/token hardening, rate limiting, CSRF if cookie sessions, upload MIME/size hardening, safe API errors, no secrets in logs, dependency scans
  - [x] Safe API errors + security headers + hardened cloth uploads + strip app-log stacks (no auth yet)
- [ ] Durable file storage + PostgreSQL migrations for production
- [ ] Metrics endpoints for floor dashboard
- [ ] Loom utilization / production reports

## Run locally (H2)

```bash
./podman-run.sh
# or
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Smoke:

```bash
curl -s http://localhost:8080/api/rolls/ROLL-001
curl -s http://localhost:8080/api/catalog
```

## Main APIs

| Method | Path | Notes |
|--------|------|--------|
| GET | `/api/catalog` | Looms, designs, customers, cloth images, next roll |
| GET/POST | `/api/rolls` | List (optional `status`), create |
| GET/PATCH | `/api/rolls/{rollId}` | Fetch / update status |
| GET/POST | `/api/paavus` | List / create |
| GET | `/api/paavus/{id}` | Detail |
| PATCH | `/api/paavus/{id}/status` | Floor status |
| POST | `/api/paavus/{id}/yarn-receipts` | Yarn received |
| GET/POST/PUT/DELETE | `/api/customers` | Customer master |
| GET/POST | `/api/looms` | List / add loom |
| POST | `/api/looms/{n}/load` \| `/unload` | Mount / unload paavu |
| GET/POST | `/api/cloth-images` | Gallery / upload |
| GET/POST | `/api/deliveries` | Challans |
| GET | `/api/logs`, `/api/app-logs` | Activity / runtime |

## Tests

```bash
mvn test
```
