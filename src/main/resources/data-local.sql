INSERT INTO customers (id, name, phone, notes) VALUES
    (1, 'Southern Textiles', '9876543210', 'Job-work weft/dobby'),
    (2, 'Metro Garments', '9876501234', NULL),
    (3, 'Coastal Weaves', NULL, 'Regular monthly orders');

INSERT INTO customer_id_sequence (id, next_value) VALUES (1, 4);

INSERT INTO designs (design_number, name, image_url) VALUES
    ('DSG-101', 'Floral Cotton', '/designs/dsg-101.svg'),
    ('DSG-102', 'Stripe Twill', '/designs/dsg-102.svg'),
    ('DSG-103', 'Checkered', '/designs/dsg-103.svg'),
    ('DSG-104', 'Plain Weave', '/designs/dsg-104.svg');

INSERT INTO cloth_images (name, stored_name, image_url, created_at) VALUES
    ('Floral Cotton', 'seed-dsg-101.svg', '/designs/dsg-101.svg', CURRENT_TIMESTAMP),
    ('Stripe Twill', 'seed-dsg-102.svg', '/designs/dsg-102.svg', CURRENT_TIMESTAMP),
    ('Checkered', 'seed-dsg-103.svg', '/designs/dsg-103.svg', CURRENT_TIMESTAMP),
    ('Plain Weave', 'seed-dsg-104.svg', '/designs/dsg-104.svg', CURRENT_TIMESTAMP);

INSERT INTO paavu_id_sequence (id, next_value) VALUES (1, 4);

INSERT INTO paavus (
    id, paavu_code, customer_id, customer_name,
    weft_design_number, dobby_design_number,
    cloth_image_url, weft_image_url, dobby_image_url,
    order_meters, required_woven_meters, status, created_at
) VALUES
    (1, 'PAAVU-001', 1, 'Southern Textiles', 'DSG-101', 'DSG-102',
     '/designs/dsg-101.svg', '/designs/dsg-101.svg', '/designs/dsg-102.svg',
     500.00, 480.00, 'RUNNING', CURRENT_TIMESTAMP),
    (2, 'PAAVU-002', 2, 'Metro Garments', 'DSG-103', 'DSG-104',
     '/designs/dsg-103.svg', '/designs/dsg-103.svg', '/designs/dsg-104.svg',
     300.00, 280.00, 'IN_GROUND', CURRENT_TIMESTAMP),
    (3, 'PAAVU-003', 3, 'Coastal Weaves', 'DSG-102', 'DSG-101',
     '/designs/dsg-102.svg', '/designs/dsg-102.svg', '/designs/dsg-101.svg',
     220.00, 200.00, 'OPEN', CURRENT_TIMESTAMP);

INSERT INTO paavu_yarns (paavu_id, role, color, yarn_size, required_kg) VALUES
    (1, 'WEFT', 'Ivory', '40s', 85.00),
    (1, 'DOBBY', 'Maroon', '2/60s', 40.00),
    (2, 'WEFT', 'Navy', '32s', 60.00),
    (2, 'DOBBY', 'White', '2/40s', 28.00),
    (3, 'WEFT', 'Beige', '40s', 45.00),
    (3, 'DOBBY', 'Brown', '2/60s', 22.00);

INSERT INTO yarn_receipts (paavu_id, received_on, kg_received, extra_kg, notes) VALUES
    (1, CURRENT_DATE, 80.00, 2.50, 'First lot from customer'),
    (1, CURRENT_DATE, 42.00, 1.00, 'Dobby yarn lot');

INSERT INTO looms (loom_number, name, current_paavu_id) VALUES
    ('L-01', 'Loom 1', 1),
    ('L-02', 'Loom 2', NULL),
    ('L-03', 'Loom 3', NULL),
    ('L-04', 'Loom 4', NULL);

INSERT INTO loom_assignments (loom_number, paavu_id, started_at, ended_at) VALUES
    ('L-01', 1, CURRENT_TIMESTAMP, NULL);

INSERT INTO rolls (
    roll_id, job_id, paavu_id, meters, status, loom_number,
    design_number, weft_design_number, dobby_design_number, cloth_image_url,
    customer_id, customer_name, first_piece
) VALUES
    ('ROLL-001', 1, 1, 125.50, 'PRODUCED', 'L-01',
     'DSG-101', 'DSG-101', 'DSG-102', '/designs/dsg-101.svg',
     1, 'Southern Textiles', TRUE),
    ('ROLL-002', 1, 1, 110.00, 'PRODUCED', 'L-01',
     'DSG-101', 'DSG-101', 'DSG-102', '/designs/dsg-101.svg',
     1, 'Southern Textiles', FALSE),
    ('ROLL-003', 1, 1, 95.00, 'PRODUCED', 'L-01',
     'DSG-102', 'DSG-102', 'DSG-101', '/designs/dsg-102.svg',
     1, 'Southern Textiles', FALSE),
    ('ROLL-004', 1, 1, 80.00, 'PRODUCED', 'L-01',
     'DSG-101', 'DSG-101', 'DSG-102', '/designs/dsg-101.svg',
     1, 'Southern Textiles', FALSE),
    ('ROLL-005', 2, 2, 88.00, 'PRODUCED', 'L-02',
     'DSG-103', 'DSG-103', 'DSG-104', '/designs/dsg-103.svg',
     2, 'Metro Garments', TRUE);

INSERT INTO roll_events (roll_id, event_type, job_id, meters, status, message, created_at)
VALUES
    ('ROLL-001', 'PRODUCTION_CREATED', 1, 125.50, 'PRODUCED',
     'Production recorded for roll ROLL-001 — 125.50 m on loom L-01, paavu PAAVU-001, design DSG-101 for Southern Textiles',
     CURRENT_TIMESTAMP),
    ('ROLL-002', 'PRODUCTION_CREATED', 1, 110.00, 'PRODUCED',
     'Production recorded for roll ROLL-002 — 110.00 m on loom L-01, paavu PAAVU-001, design DSG-101 for Southern Textiles',
     CURRENT_TIMESTAMP),
    ('ROLL-003', 'PRODUCTION_CREATED', 1, 95.00, 'PRODUCED',
     'Production recorded for roll ROLL-003 — 95.00 m on loom L-01, paavu PAAVU-001, design DSG-102 for Southern Textiles',
     CURRENT_TIMESTAMP),
    ('ROLL-004', 'PRODUCTION_CREATED', 1, 80.00, 'PRODUCED',
     'Production recorded for roll ROLL-004 — 80.00 m on loom L-01, paavu PAAVU-001, design DSG-101 for Southern Textiles',
     CURRENT_TIMESTAMP),
    ('ROLL-005', 'PRODUCTION_CREATED', 2, 88.00, 'PRODUCED',
     'Production recorded for roll ROLL-005 — 88.00 m, paavu PAAVU-002, design DSG-103 for Metro Garments',
     CURRENT_TIMESTAMP);

INSERT INTO roll_id_sequence (id, next_value) VALUES (1, 6);
INSERT INTO delivery_id_sequence (id, next_value) VALUES (1, 1);
INSERT INTO bill_id_sequence (id, next_value) VALUES (1, 1);
INSERT INTO bank_account_id_sequence (id, next_value) VALUES (1, 2);

INSERT INTO bank_accounts (id, bank_name, account_name, account_number, ifsc, is_default, created_at)
VALUES (1, 'Local Co-op Bank', 'Sky Textile', '123456789012', 'COOP0001234', TRUE, CURRENT_TIMESTAMP);

INSERT INTO employee_id_sequence (id, next_value) VALUES (1, 7);
INSERT INTO salary_run_id_sequence (id, next_value) VALUES (1, 1);

INSERT INTO employees (id, employee_code, name, phone, role, employment_type, default_shift, pay_frequency, wage_rate, active, notes, created_at) VALUES
    (1, 'EMP-001', 'Ravi Kumar', '9876500001', 'WEAVER', 'PERMANENT', 'DAY', 'WEEKLY', 3900.00, TRUE, 'Loom 1–2 day shift', CURRENT_TIMESTAMP),
    (2, 'EMP-002', 'Senthil M', '9876500002', 'WEAVER', 'PERMANENT', 'NIGHT', 'WEEKLY', 4200.00, TRUE, 'Night shift weaver', CURRENT_TIMESTAMP),
    (3, 'EMP-003', 'Murugan', '9876500003', 'ALTERNATE_WEAVER', 'TEMPORARY', 'DAY', 'DAILY', 650.00, TRUE, 'Fills in for a day or two — daily wage', CURRENT_TIMESTAMP),
    (4, 'EMP-004', 'Karthik S', '9876500004', 'SUPERVISOR', 'PERMANENT', 'DAY', 'WEEKLY', 5500.00, TRUE, 'Floor supervisor', CURRENT_TIMESTAMP),
    (5, 'EMP-005', 'Priya R', '9876500005', 'MANAGER', 'PERMANENT', NULL, 'MONTHLY', 32000.00, TRUE, 'Mill manager — monthly salary', CURRENT_TIMESTAMP),
    (6, 'EMP-006', 'Velu P', '9876500006', 'ELECTRICIAN', 'PERMANENT', 'DAY', 'WEEKLY', 4800.00, TRUE, 'Loom electrical maintenance', CURRENT_TIMESTAMP);
