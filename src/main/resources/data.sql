-- USERS
-- seed emails are intentionally different from Postman test emails
-- to prevent duplicate email conflicts if collection is run fresh

-- admin@zorvyn.com / admin@Zorvyn#123
INSERT INTO users (user_id, email, role, encoded_password, status, created_at)
SELECT gen_random_uuid(), 'admin@zorvyn.com', 'ADMIN',
       '$2a$10$GUqyV2rVnVtRF6a2p94iDeF3gr2Yb6P/a/aUuPy3Dggc1h0wepljK',
       'ACTIVE', NOW()
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@zorvyn.com');

-- demo.analyst@zorvyn.com / Analyst@Zorvyn#1
INSERT INTO users (user_id, email, role, encoded_password, status, created_at)
SELECT gen_random_uuid(), 'demo.analyst@zorvyn.com', 'ANALYST',
       '$2a$10$1RmMaXofN59Rwid03fxlVe9syC67qboz/HqLtd/jc4vkbbKqx.B1y',
       'ACTIVE', NOW()
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.analyst@zorvyn.com');

-- demo.viewer@zorvyn.com / Viewer@Zorvyn#1
INSERT INTO users (user_id, email, role, encoded_password, status, created_at)
SELECT gen_random_uuid(), 'demo.viewer@zorvyn.com', 'VIEWER',
       '$2a$10$qAk00zrzXMzg2DP6Zj2Gi.XMTf2w0r.YUXtIxXPbMyBzfZqy6JtZu',
       'ACTIVE', NOW()
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'demo.viewer@zorvyn.com');


-- FINANCIAL RECORDS

INSERT INTO financial_records (record_id, user_id, amount, type, category, date, notes, created_at, deleted_at)
VALUES

-- February
(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'demo.analyst@zorvyn.com'),
 50000.00, 'INCOME', 'SALARY', '2026-02-01', 'February salary', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'demo.analyst@zorvyn.com'),
 14000.00, 'EXPENSE', 'RENT', '2026-02-03', 'Office rent February', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'admin@zorvyn.com'),
 7500.00, 'INCOME', 'CONSULTING', '2026-02-15', 'Consulting engagement', NOW(), NULL),

-- March
(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'demo.analyst@zorvyn.com'),
 50000.00, 'INCOME', 'SALARY', '2026-03-01', 'March salary', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'admin@zorvyn.com'),
 12000.00, 'INCOME', 'CLIENT_PAYMENT', '2026-03-10', 'Client project milestone', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'demo.analyst@zorvyn.com'),
 3200.00, 'EXPENSE', 'TRAVEL', '2026-03-14', 'Client site visit', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'demo.analyst@zorvyn.com'),
 1800.00, 'EXPENSE', 'UTILITIES', '2026-03-20', 'Electricity and internet', NOW(), NULL),

-- Soft deleted record — exists in DB but invisible to all API queries and dashboard totals
(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'admin@zorvyn.com'),
 20000.00, 'INCOME', 'CLIENT_PAYMENT', '2026-03-25', 'Soft deleted — excluded from all results',
 NOW(), NOW()),

-- April
(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'demo.analyst@zorvyn.com'),
 50000.00, 'INCOME', 'SALARY', '2026-04-01', 'April salary', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'admin@zorvyn.com'),
 15000.00, 'EXPENSE', 'RENT', '2026-04-02', 'Office rent April', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'admin@zorvyn.com'),
 9500.00, 'INCOME', 'CLIENT_PAYMENT', '2026-04-10', 'Second project payment', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'demo.analyst@zorvyn.com'),
 2400.00, 'EXPENSE', 'FOOD', '2026-04-15', 'Team lunch and offsite', NOW(), NULL),

(gen_random_uuid(), (SELECT user_id FROM users WHERE email = 'admin@zorvyn.com'),
 5000.00, 'EXPENSE', 'OTHER', '2026-04-20', 'Equipment purchase', NOW(), NULL);