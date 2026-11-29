-- Empty mill bootstrap: ID sequences only (no demo customers / rolls).
-- Safe to re-run on init only (fresh volume).

INSERT INTO customer_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO paavu_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO roll_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO delivery_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO bill_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO bank_account_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO employee_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO salary_run_id_sequence (id, next_value) VALUES (1, 1)
ON CONFLICT (id) DO NOTHING;
