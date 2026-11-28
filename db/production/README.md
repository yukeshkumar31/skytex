# Production schema

`001_core_schema.sql` is the finalized PostgreSQL model for Sky Textile mill ops.

It is **not applied** to the running app yet. Local demo still uses H2 (`schema-local.sql`).

## Domain map

| Area | Tables |
|------|--------|
| Masters | `customers`, `customer_contacts`, `cloth_images`, `designs`, `looms`, `bank_accounts`, `employees`, `advance_types` |
| Orders | `paavus`, `paavu_yarns`, `yarn_receipts`, `loom_assignments` |
| Floor | `rolls`, `mill_events` |
| Delivery | `deliveries`, `delivery_rolls` |
| Billing | `paavu_debited_meters`, `bills`, `bill_lines`, `bill_payments` |
| Payroll | `employee_shifts`, `employee_shift_looms`, `employee_advances`, `salary_runs`, `salary_lines`, `employee_advance_recoveries` |

## Apply (when ready)

```bash
psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f db/production/001_core_schema.sql
```

Then point Spring at Postgres with `ddl-auto: validate` and adopt entities to match this file.

## Locked decisions (summary)

- Photos: ids on the order; URL only on `cloth_images`
- Mount: open `loom_assignments` only
- Challan/bill: GST/address from `customers`; copy `customer_name` only
- Challan totals: `roll_count` + `total_meters` stored
- No `bill_paavus`; `bill_lines` is the link; multiple bills per paavu allowed
- Debited meters replace “cuts”
- Log table: `mill_events` (replaces overloaded `roll_events`)
- Shifts: day and night same calendar date allowed
