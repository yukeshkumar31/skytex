# Runtime Postgres schema (current app)

Used by `podman-run-prod.sh` on the mill laptop.

- `001_app_schema.sql` — tables matching today’s JPA entities  
- `002_bootstrap.sql` — empty mill ID sequences  

Applied automatically on first Postgres volume create.  
The redesigned draft lives in `../production/` and is not applied here yet.
