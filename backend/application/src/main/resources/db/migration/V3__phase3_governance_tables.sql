-- Phase 3 governance modules (architecture, dependency, risk, workflow).
-- These tables back the entities introduced in architecture-management, risk-management,
-- and workflow-management modules.

CREATE TABLE IF NOT EXISTS architectures (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,
    created_date DATE,
    last_modified_date DATE
);

CREATE TABLE IF NOT EXISTS modules (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    technology_stack VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    created_date DATE,
    architecture_id BIGINT REFERENCES architectures(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS dependencies (
    id BIGSERIAL PRIMARY KEY,
    source_module VARCHAR(100) NOT NULL,
    target_module VARCHAR(100) NOT NULL,
    dependency_type VARCHAR(50) NOT NULL,
    description TEXT,
    impact_analysis VARCHAR(255),
    created_date DATE
);

CREATE TABLE IF NOT EXISTS risks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    risk_score DOUBLE PRECISION NOT NULL,
    category VARCHAR(100),
    status VARCHAR(50) NOT NULL,
    detected_date DATE,
    mitigation_date DATE,
    software_id UUID REFERENCES software(id)
);

CREATE TABLE IF NOT EXISTS workflows (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    status VARCHAR(50) NOT NULL,
    created_date DATE,
    last_executed_date DATE
);

CREATE TABLE IF NOT EXISTS workflow_tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    assigned_to VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    priority VARCHAR(20),
    due_date DATE,
    completed_date DATE,
    workflow_id BIGINT REFERENCES workflows(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_modules_architecture_id ON modules(architecture_id);
CREATE INDEX IF NOT EXISTS idx_risks_software_id ON risks(software_id);
CREATE INDEX IF NOT EXISTS idx_workflow_tasks_workflow_id ON workflow_tasks(workflow_id);
CREATE INDEX IF NOT EXISTS idx_workflow_tasks_status_due_date ON workflow_tasks(status, due_date);
