-- ======================================================
-- KERNOVA ERP - RESOURCE PLANNING MIGRATION
-- Run once against the existing Kernova-db database.
-- ======================================================

CREATE TABLE IF NOT EXISTS resource_allocations (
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

CREATE INDEX IF NOT EXISTS idx_resource_allocations_employee ON resource_allocations(employee_id);
CREATE INDEX IF NOT EXISTS idx_resource_allocations_project ON resource_allocations(project_id);
CREATE INDEX IF NOT EXISTS idx_resource_allocations_status ON resource_allocations(status);
CREATE INDEX IF NOT EXISTS idx_resource_allocations_date_range ON resource_allocations(start_date, end_date);

-- Add check constraint to ensure end_date >= start_date
ALTER TABLE resource_allocations
  ADD CONSTRAINT chk_resource_allocations_date_range
  CHECK (end_date >= start_date);