-- ===========================
-- ROLES
-- ===========================
CREATE TABLE roles (
  id SERIAL PRIMARY KEY,
  name VARCHAR(30)
);

-- ===========================
-- USERS
-- ===========================
CREATE TABLE users (
  id SERIAL PRIMARY KEY,
  username VARCHAR(100),
  email VARCHAR(150),
  password VARCHAR(255),
  role_id INT,
  status VARCHAR(20),
  created_at TIMESTAMP
);

-- ===========================
-- CLIENTS
-- ===========================
CREATE TABLE clients (
  id_client SERIAL PRIMARY KEY,
  user_id INT,
  reference VARCHAR(20) UNIQUE,
  company_name VARCHAR(150),
  logo VARCHAR(255),
  sector VARCHAR(100),
  website VARCHAR(150),
  email VARCHAR(150) UNIQUE,
  phone VARCHAR(20),
  fax VARCHAR(20),
  address TEXT,
  city VARCHAR(100),
  postal_code VARCHAR(20),
  country VARCHAR(100),
  source VARCHAR(100),
  description TEXT,
  score INT,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);

-- ===========================
-- CONTACTS
-- ===========================
CREATE TABLE contacts (
  id_contact SERIAL PRIMARY KEY,
  client_id INT,
  first_name VARCHAR(100),
  last_name VARCHAR(100),
  position VARCHAR(100),
  department VARCHAR(100),
  email VARCHAR(150),
  phone VARCHAR(20),
  mobile VARCHAR(20),
  is_primary BOOLEAN,
  notes TEXT
);

-- ===========================
-- DEPARTMENTS
-- ===========================
CREATE TABLE departments (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100)
);

-- ===========================
-- POSITIONS
-- ===========================
CREATE TABLE positions (
  id SERIAL PRIMARY KEY,
  title VARCHAR(100)
);

-- ===========================
-- EMPLOYEES
-- ===========================
CREATE TABLE employees (
  id SERIAL PRIMARY KEY,
  user_id INT,
  department_id INT,
  position_id INT,
  phone VARCHAR(20),
  hire_date DATE,
  availability VARCHAR(30)
);

-- ===========================
-- SKILLS
-- ===========================
CREATE TABLE skills (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100)
);

-- ===========================
-- EMPLOYEE SKILLS
-- ===========================
CREATE TABLE employee_skills (
  employee_id INT,
  skill_id INT,
  level VARCHAR(30),
  PRIMARY KEY (employee_id, skill_id)
);

-- ===========================
-- APPOINTMENTS
-- ===========================
CREATE TABLE appointments (
  id_appointment SERIAL PRIMARY KEY,
  client_id INT,
  admin_id INT,
  subject VARCHAR(200),
  description TEXT,
  appointment_date TIMESTAMP,
  location VARCHAR(150),
  status VARCHAR(30),
  created_at TIMESTAMP
);

-- ===========================
-- QUOTES
-- ===========================
CREATE TABLE quotes (
  id_quote SERIAL PRIMARY KEY,
  client_id INT,
  admin_id INT,
  reference VARCHAR(30) UNIQUE,
  title VARCHAR(200),
  amount DECIMAL,
  tax DECIMAL,
  discount DECIMAL,
  total DECIMAL,
  issue_date DATE,
  expiration_date DATE,
  status VARCHAR(30)
);

-- ===========================
-- CONTRACTS
-- ===========================
CREATE TABLE contracts (
  id_contract SERIAL PRIMARY KEY,
  client_id INT,
  quote_id INT,
  admin_id INT,
  reference VARCHAR(30) UNIQUE,
  title VARCHAR(150),
  description TEXT,
  contract_type VARCHAR(100),
  start_date DATE,
  end_date DATE,
  amount DECIMAL,
  currency VARCHAR(10),
  status VARCHAR(30),
  signed_date DATE,
  signed_by VARCHAR(150),
  created_at TIMESTAMP
);

-- ===========================
-- INVOICES
-- ===========================
CREATE TABLE invoices (
  id_invoice SERIAL PRIMARY KEY,
  client_id INT,
  contract_id INT,
  admin_id INT,
  reference VARCHAR(30),
  amount DECIMAL,
  tax DECIMAL,
  total DECIMAL,
  payment_status VARCHAR(30),
  issue_date DATE,
  due_date DATE
);

-- ===========================
-- PAYMENTS
-- ===========================
CREATE TABLE payments (
  id_payment SERIAL PRIMARY KEY,
  invoice_id INT,
  amount DECIMAL,
  payment_method VARCHAR(50),
  payment_date DATE,
  reference VARCHAR(50),
  status VARCHAR(30),
  notes TEXT
);

-- ===========================
-- DOCUMENTS
-- ===========================
CREATE TABLE documents (
  id_document SERIAL PRIMARY KEY,
  client_id INT,
  uploaded_by INT,
  title VARCHAR(200),
  category VARCHAR(100),
  file_name VARCHAR(255),
  file_path VARCHAR(255),
  file_type VARCHAR(50),
  version VARCHAR(20),
  description TEXT,
  uploaded_at TIMESTAMP
);

-- ===========================
-- NOTIFICATIONS
-- ===========================
CREATE TABLE notifications (
  id_notification SERIAL PRIMARY KEY,
  user_id INT,
  client_id INT,
  title VARCHAR(200),
  message TEXT,
  type VARCHAR(50),
  is_read BOOLEAN,
  created_at TIMESTAMP
);

-- ===========================
-- PROJECTS
-- ===========================
CREATE TABLE projects (
  id SERIAL PRIMARY KEY,
  client_id INT,
  contract_id INT,
  name VARCHAR(150),
  description TEXT,
  budget DECIMAL,
  priority VARCHAR(20),
  status VARCHAR(30),
  current_phase VARCHAR(30),
  progress INT,
  start_date DATE,
  end_date DATE
);

-- ===========================
-- PROJECT DOCUMENTS
-- ===========================
CREATE TABLE project_documents (
  id SERIAL PRIMARY KEY,
  project_id INT,
  title VARCHAR(150),
  category VARCHAR(50),
  version VARCHAR(20),
  file_path VARCHAR(255),
  uploaded_by INT,
  uploaded_at TIMESTAMP
);

-- ===========================
-- TEAMS
-- ===========================
CREATE TABLE teams (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100),
  leader_id INT
);

-- ===========================
-- TEAM MEMBERS
-- ===========================
CREATE TABLE team_members (
  team_id INT NOT NULL,
  employee_id INT NOT NULL,
  PRIMARY KEY (team_id, employee_id),
  FOREIGN KEY (team_id) REFERENCES teams(id) ON DELETE CASCADE,
  FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

-- ===========================
-- TASKS
-- ===========================
CREATE TABLE tasks (
  id SERIAL PRIMARY KEY,
  project_id INT,
  employee_id INT,
  title VARCHAR(150),
  description TEXT,
  priority VARCHAR(20),
  status VARCHAR(30),
  deadline DATE
);

-- ======================================================
-- FOREIGN KEY RELATIONSHIPS
-- ======================================================


-- ======================================================
-- PERFORMANCE MANAGEMENT (RH)
-- ======================================================

CREATE TABLE performance_criteria (
  id SERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  description VARCHAR(500),
  weight DOUBLE PRECISION NOT NULL DEFAULT 1.0,
  active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE performance_reviews (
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

CREATE TABLE performance_evaluations (
  id SERIAL PRIMARY KEY,
  review_id INT NOT NULL,
  criterion_id INT NOT NULL,
  score INT NOT NULL CHECK (score BETWEEN 0 AND 100),
  comment VARCHAR(500),
  FOREIGN KEY (review_id) REFERENCES performance_reviews(id) ON DELETE CASCADE,
  FOREIGN KEY (criterion_id) REFERENCES performance_criteria(id),
  CONSTRAINT uq_review_criterion UNIQUE (review_id, criterion_id)
);

CREATE INDEX idx_performance_reviews_employee ON performance_reviews(employee_id);
CREATE INDEX idx_performance_reviews_status ON performance_reviews(status);
CREATE INDEX idx_performance_reviews_date ON performance_reviews(review_date);


-- ======================================================
-- RESOURCE PLANNING (RH)
-- ======================================================

CREATE TABLE resource_allocations (
  id SERIAL PRIMARY KEY,
  employee_id INT NOT NULL,
  project_id INT NOT NULL,
  allocation_percentage INT NOT NULL CHECK (allocation_percentage >= 0 AND allocation_percentage <= 100),
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  role VARCHAR(100),
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP,
  FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
  FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

CREATE INDEX idx_resource_allocations_employee ON resource_allocations(employee_id);
CREATE INDEX idx_resource_allocations_project ON resource_allocations(project_id);
CREATE INDEX idx_resource_allocations_status ON resource_allocations(status);
CREATE INDEX idx_resource_allocations_date_range ON resource_allocations(start_date, end_date);

ALTER TABLE resource_allocations
  ADD CONSTRAINT chk_resource_allocations_date_range
  CHECK (end_date >= start_date);
