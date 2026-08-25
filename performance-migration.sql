-- ======================================================
-- KERNOVA ERP - PERFORMANCE MANAGEMENT MIGRATION
-- Run once against the existing Kernova-db database.
-- ======================================================

CREATE TABLE IF NOT EXISTS performance_criteria (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  description VARCHAR(500),
  weight DOUBLE PRECISION NOT NULL DEFAULT 1.0,
  active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS performance_reviews (
  id SERIAL PRIMARY KEY,
  employee_id INT NOT NULL,
  reviewer_id INT,
  review_period VARCHAR(50) NOT NULL,
  review_date DATE NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  overall_score DOUBLE PRECISION,
  comments TEXT,
  strengths TEXT,
  improvement_areas TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
  FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
  FOREIGN KEY (reviewer_id) REFERENCES employees(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS performance_evaluations (
  id SERIAL PRIMARY KEY,
  review_id INT NOT NULL,
  criterion_id INT NOT NULL,
  score INT NOT NULL CHECK (score BETWEEN 0 AND 100),
  comment VARCHAR(500),
  FOREIGN KEY (review_id) REFERENCES performance_reviews(id) ON DELETE CASCADE,
  FOREIGN KEY (criterion_id) REFERENCES performance_criteria(id),
  CONSTRAINT uq_review_criterion UNIQUE (review_id, criterion_id)
);

CREATE INDEX IF NOT EXISTS idx_performance_reviews_employee ON performance_reviews(employee_id);
CREATE INDEX IF NOT EXISTS idx_performance_reviews_status ON performance_reviews(status);
CREATE INDEX IF NOT EXISTS idx_performance_reviews_date ON performance_reviews(review_date);

-- Default evaluation criteria (the app also seeds these automatically on first boot)
INSERT INTO performance_criteria (name, description, weight, active) VALUES
  ('Productivity', 'Volume of work delivered within the period', 2.0, TRUE),
  ('Quality of work', 'Accuracy, completeness and standards compliance', 2.0, TRUE),
  ('Teamwork', 'Collaboration and support towards colleagues', 1.5, TRUE),
  ('Communication', 'Clarity, listening and information sharing', 1.0, TRUE),
  ('Reliability', 'Punctuality, commitment and consistency', 1.5, TRUE),
  ('Technical skills', 'Mastery of tools and technologies for the role', 2.0, TRUE),
  ('Leadership', 'Initiative, mentoring and decision making', 1.0, TRUE),
  ('Problem solving', 'Analyzing issues and proposing solutions', 1.0, TRUE)
ON CONFLICT (name) DO NOTHING;
