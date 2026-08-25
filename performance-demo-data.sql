-- ======================================================
-- KERNOVA ERP - PERFORMANCE FEATURE DEMO DATA
-- Safe to run multiple times (idempotent).
-- Run AFTER performance-migration.sql (or once the app has started once,
-- which creates the tables and seeds the criteria automatically).
--
-- Run with:
--   psql -U postgres -d Kernova-db -f performance-demo-data.sql
--
-- All demo accounts use the password: demo1234
-- ======================================================

-- ------------------------------------------------------
-- 1) DEPARTMENTS & POSITIONS
-- ------------------------------------------------------
INSERT INTO departments (name)
SELECT v.name FROM (VALUES ('Engineering'), ('Sales')) AS v(name)
WHERE NOT EXISTS (SELECT 1 FROM departments d WHERE d.name = v.name);

INSERT INTO positions (title)
SELECT v.title FROM (VALUES ('Software Engineer'), ('Sales Representative'), ('Team Lead')) AS v(title)
WHERE NOT EXISTS (SELECT 1 FROM positions p WHERE p.title = v.title);

-- ------------------------------------------------------
-- 2) DEMO USERS (password for ALL: demo1234)
--    Alice = ADMIN (creates/approves reviews)
--    Bob/Carol/Dave/Erin = EMPLOYEE (see only their own completed/approved reviews)
-- ------------------------------------------------------
INSERT INTO users (username, email, password, role_id, status, created_at)
SELECT v.username, v.email,
       '$2a$10$.vK0gWUJpiVkxVxCOs1x3OG5RMU3Zew56Gxrfoae6wMW7a16Z2vdi',
       (SELECT id FROM roles WHERE name = v.role),
       'ACTIVE', NOW()
FROM (VALUES
  ('Alice Manager', 'alice.manager@kernova.com', 'ADMIN'),
  ('Bob Dev',       'bob.dev@kernova.com',       'EMPLOYEE'),
  ('Carol Dev',     'carol.dev@kernova.com',     'EMPLOYEE'),
  ('Dave Sales',    'dave.sales@kernova.com',    'EMPLOYEE'),
  ('Erin New',      'erin.new@kernova.com',      'EMPLOYEE')
) AS v(username, email, role)
WHERE NOT EXISTS (SELECT 1 FROM users u WHERE u.email = v.email);

-- ------------------------------------------------------
-- 3) EMPLOYEES linked to those users
-- ------------------------------------------------------
INSERT INTO employees (user_id, department_id, position_id, phone, hire_date, availability)
SELECT u.id, d.id, p.id, v.phone, v.hire_date::date, 'AVAILABLE'
FROM (VALUES
  ('alice.manager@kernova.com', 'Engineering', 'Team Lead',           '+216 55 000 001', '2022-01-10'),
  ('bob.dev@kernova.com',       'Engineering', 'Software Engineer',   '+216 55 000 002', '2023-03-15'),
  ('carol.dev@kernova.com',     'Engineering', 'Software Engineer',   '+216 55 000 003', '2023-09-01'),
  ('dave.sales@kernova.com',    'Sales',       'Sales Representative','+216 55 000 004', '2021-06-20'),
  ('erin.new@kernova.com',      'Engineering', 'Software Engineer',   '+216 55 000 005', '2026-02-01')
) AS v(email, dept, pos, phone, hire_date)
JOIN users u        ON u.email = v.email
JOIN departments d  ON d.name  = v.dept
JOIN positions p    ON p.title = v.pos
WHERE NOT EXISTS (SELECT 1 FROM employees e WHERE e.user_id = u.id);

-- Helper views for readability (dropped at the end)
CREATE TEMP VIEW emp AS
  SELECT e.id AS employee_id, u.email FROM employees e JOIN users u ON u.id = e.user_id;

CREATE TEMP VIEW mgr AS
  SELECT e.id AS employee_id FROM employees e JOIN users u ON u.id = e.user_id
  WHERE u.email = 'alice.manager@kernova.com';

-- ------------------------------------------------------
-- 4) PERFORMANCE REVIEWS
--    overall_score = SUM(score * weight) / SUM(weight), rounded to 2 decimals
-- ------------------------------------------------------
INSERT INTO performance_reviews (employee_id, reviewer_id, review_period, review_date, status,
                                 overall_score, comments, strengths, improvement_areas)
SELECT e.employee_id, m.employee_id, v.period, v.rdate::date, v.status,
       v.score, v.comments, v.strengths, v.improve
FROM (VALUES
  -- Bob: top performer, fully approved history
  ('bob.dev@kernova.com', 'Q4-2025', '2025-12-31', 'APPROVED',
   91.78, 'Outstanding quarter.', 'Delivered ahead of schedule consistently.',
   'Could delegate more.'),
  ('bob.dev@kernova.com', 'Q1-2026', '2026-03-31', 'COMPLETED',
   89.57, 'Another strong period.', 'Deep technical expertise.',
   'Documentation habits.'),
  -- Carol: solid mid performer
  ('carol.dev@kernova.com', 'Q4-2025', '2025-12-31', 'APPROVED',
   71.63, 'Good progress this quarter.', 'Reliable teammate.',
   'Estimation accuracy.'),
  ('carol.dev@kernova.com', 'Q1-2026', '2026-03-31', 'IN_PROGRESS',
   72.00, NULL, NULL, NULL),
  -- Dave: needs improvement
  ('dave.sales@kernova.com', 'Q4-2025', '2025-12-31', 'APPROVED',
   45.77, 'Below expectations.', 'Client friendliness.',
   'Pipeline discipline and follow-ups.'),
  -- Erin: brand new draft, nothing scored yet
  ('erin.new@kernova.com', 'Q1-2026', '2026-03-31', 'DRAFT',
   NULL, NULL, NULL, NULL)
) AS v(email, period, rdate, status, score, comments, strengths, improve)
JOIN emp e ON e.email = v.email
CROSS JOIN mgr m
WHERE NOT EXISTS (
  SELECT 1 FROM performance_reviews pr
  WHERE pr.employee_id = e.employee_id AND pr.review_period = v.period
);

-- ------------------------------------------------------
-- 5) EVALUATIONS per review (criteria matched by name)
-- ------------------------------------------------------
INSERT INTO performance_evaluations (review_id, criterion_id, score, comment)
SELECT pr.id, c.id, ev.score, ev.comment
FROM (VALUES
  ('bob.dev@kernova.com', 'Q4-2025', 'Productivity',      95, 'Excellent throughput'),
  ('bob.dev@kernova.com', 'Q4-2025', 'Quality of work',   90, 'Very clean deliverables'),
  ('bob.dev@kernova.com', 'Q4-2025', 'Teamwork',          92, 'Mentors juniors willingly'),
  ('bob.dev@kernova.com', 'Q4-2025', 'Reliability',       88, 'Never misses deadlines'),
  ('bob.dev@kernova.com', 'Q4-2025', 'Technical skills',  93, 'Go-to person for hard bugs'),

  ('bob.dev@kernova.com', 'Q1-2026', 'Productivity',      92, NULL),
  ('bob.dev@kernova.com', 'Q1-2026', 'Quality of work',   89, NULL),
  ('bob.dev@kernova.com', 'Q1-2026', 'Communication',     85, 'Clear status updates'),
  ('bob.dev@kernova.com', 'Q1-2026', 'Technical skills',  90, NULL),

  ('carol.dev@kernova.com', 'Q4-2025', 'Productivity',     70, 'Meets most deadlines'),
  ('carol.dev@kernova.com', 'Q4-2025', 'Quality of work',  74, NULL),
  ('carol.dev@kernova.com', 'Q4-2025', 'Teamwork',         68, 'Works well within team'),
  ('carol.dev@kernova.com', 'Q4-2025', 'Reliability',      76, NULL),
  ('carol.dev@kernova.com', 'Q4-2025', 'Problem solving',  69, 'Growing confidence'),

  ('carol.dev@kernova.com', 'Q1-2026', 'Productivity',     73, NULL),
  ('carol.dev@kernova.com', 'Q1-2026', 'Quality of work',  71, NULL),

  ('dave.sales@kernova.com', 'Q4-2025', 'Productivity',     42, 'Missed quarterly target'),
  ('dave.sales@kernova.com', 'Q4-2025', 'Quality of work',  48, NULL),
  ('dave.sales@kernova.com', 'Q4-2025', 'Communication',    50, 'Responsive with clients'),
  ('dave.sales@kernova.com', 'Q4-2025', 'Reliability',      45, 'Inconsistent follow-ups')
) AS ev(email, period, criterion, score, comment)
JOIN performance_criteria c ON c.name = ev.criterion
JOIN emp e                  ON e.email = ev.email
JOIN performance_reviews pr ON pr.employee_id = e.employee_id AND pr.review_period = ev.period
ON CONFLICT (review_id, criterion_id) DO NOTHING;

DROP VIEW emp;
DROP VIEW mgr;

-- ======================================================
-- DONE. Start the app and log in:
--   Admin (sees everything):  alice.manager@kernova.com / demo1234
--   Employee (scoped view):   bob.dev@kernova.com / demo1234
-- Go to sidebar -> Human Resources -> Performance
-- ======================================================
