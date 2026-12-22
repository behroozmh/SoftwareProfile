-- Initial PostgreSQL schema aligned with planning/04_database_design.md
-- All main tables carry audit columns and use UUID primary keys.

CREATE SEQUENCE IF NOT EXISTS software_code_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(200),
    display_name VARCHAR(200),
    external_id VARCHAR(200) UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name_fa VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE user_roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    role_id UUID NOT NULL REFERENCES roles(id),
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    CONSTRAINT uq_user_roles_user_role UNIQUE (user_id, role_id)
);

CREATE TABLE software (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name_fa VARCHAR(200) NOT NULL,
    name_en VARCHAR(200),
    description TEXT,
    owner_unit VARCHAR(200),
    product_owner VARCHAR(200),
    project_manager VARCHAR(200),
    technical_manager VARCHAR(200),
    production_team VARCHAR(200),
    start_date DATE,
    go_live_date DATE,
    lifecycle_status VARCHAR(50) DEFAULT 'پیشنهادی',
    importance_level VARCHAR(20),
    sensitivity_level VARCHAR(20),
    business_group VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    version INT NOT NULL DEFAULT 1
);

CREATE TABLE software_access (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    user_id UUID NOT NULL REFERENCES users(id),
    access_level VARCHAR(30) NOT NULL DEFAULT 'READ',
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    CONSTRAINT uq_software_access_software_user UNIQUE (software_id, user_id)
);

CREATE TABLE software_owner (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    owner_name VARCHAR(200) NOT NULL,
    role_title VARCHAR(100),
    contact_info VARCHAR(200),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_team (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    team_name VARCHAR(200) NOT NULL,
    team_type VARCHAR(50),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_module (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    module_name VARCHAR(200) NOT NULL,
    responsibility TEXT,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_version (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    version_number VARCHAR(50) NOT NULL,
    release_date DATE,
    changes_summary TEXT,
    lifecycle_status VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE technology_catalog (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    recommended_version VARCHAR(50),
    support_status VARCHAR(50),
    end_of_support_date DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_technology (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    technology_id UUID NOT NULL REFERENCES technology_catalog(id),
    version_used VARCHAR(50),
    usage_description TEXT,
    target_upgrade_version VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE server (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hostname VARCHAR(200) NOT NULL,
    ip_address VARCHAR(100),
    cpu VARCHAR(100),
    ram VARCHAR(100),
    storage VARCHAR(100),
    operating_system VARCHAR(150),
    port INT,
    domain VARCHAR(200),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_environment (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    environment_name VARCHAR(100) NOT NULL,
    environment_type VARCHAR(50),
    deployment_method VARCHAR(100),
    service_status VARCHAR(50),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE environment_server (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    environment_id UUID NOT NULL REFERENCES software_environment(id),
    server_id UUID NOT NULL REFERENCES server(id),
    role_in_environment VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    CONSTRAINT uq_environment_server UNIQUE (environment_id, server_id)
);

CREATE TABLE software_database (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    db_name VARCHAR(150) NOT NULL,
    db_type VARCHAR(100),
    db_version VARCHAR(50),
    server_id UUID REFERENCES server(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_api (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    api_name VARCHAR(200) NOT NULL,
    direction VARCHAR(20),
    protocol VARCHAR(50),
    endpoint VARCHAR(500),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_dependency (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_software_id UUID NOT NULL REFERENCES software(id),
    target_software_id UUID NOT NULL REFERENCES software(id),
    dependency_type VARCHAR(100),
    description TEXT,
    criticality VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_document (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    title VARCHAR(200) NOT NULL,
    document_type VARCHAR(50),
    uploaded_by VARCHAR(100),
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_by VARCHAR(100),
    approved_date TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE document_version (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID REFERENCES software_document(id),
    file_name VARCHAR(500) NOT NULL,
    file_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    file_data BYTEA NOT NULL,
    version_number INT NOT NULL DEFAULT 1,
    uploaded_by VARCHAR(100),
    uploaded_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE checklist_template (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    version INT NOT NULL DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE checklist_template_version (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_id UUID NOT NULL REFERENCES checklist_template(id),
    version_number INT NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    CONSTRAINT uq_checklist_template_version UNIQUE (template_id, version_number)
);

CREATE TABLE checklist_category (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_version_id UUID NOT NULL REFERENCES checklist_template_version(id),
    code VARCHAR(50),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    display_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE checklist_question (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_version_id UUID NOT NULL REFERENCES checklist_template_version(id),
    category_id UUID NOT NULL REFERENCES checklist_category(id),
    question_text TEXT NOT NULL,
    answer_type VARCHAR(50) NOT NULL DEFAULT 'boolean',
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    weight NUMERIC(5,2) NOT NULL DEFAULT 1.0,
    acceptance_criteria TEXT,
    responsible_role VARCHAR(100),
    depends_on_question_id UUID REFERENCES checklist_question(id),
    display_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE checklist_option (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    question_id UUID NOT NULL REFERENCES checklist_question(id),
    option_text VARCHAR(500) NOT NULL,
    score NUMERIC(5,2),
    display_order INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE checklist_instance (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    template_version_id UUID NOT NULL REFERENCES checklist_template_version(id),
    status VARCHAR(50) NOT NULL DEFAULT 'تکمیل نشده',
    total_score NUMERIC(5,2),
    assessed_by VARCHAR(100),
    assessed_date TIMESTAMP,
    approved_by VARCHAR(100),
    approved_date TIMESTAMP,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE checklist_response (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instance_id UUID NOT NULL REFERENCES checklist_instance(id),
    question_id UUID NOT NULL REFERENCES checklist_question(id),
    answer_text TEXT,
    answer_file VARCHAR(500),
    status VARCHAR(50),
    score NUMERIC(5,2),
    assessed_by VARCHAR(100),
    assessed_date TIMESTAMP,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    CONSTRAINT uq_checklist_response_instance_question UNIQUE (instance_id, question_id)
);

CREATE TABLE checklist_evidence (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    response_id UUID NOT NULL REFERENCES checklist_response(id),
    document_version_id UUID NOT NULL REFERENCES document_version(id),
    description TEXT,
    uploaded_by VARCHAR(100),
    uploaded_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_review (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    review_type VARCHAR(50),
    reviewer VARCHAR(100),
    review_date TIMESTAMP,
    status VARCHAR(50),
    findings TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_risk (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    likelihood INT,
    impact INT,
    risk_score INT,
    owner VARCHAR(100),
    mitigation_plan TEXT,
    due_date DATE,
    status VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE technical_debt (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    debt_type VARCHAR(100),
    technical_impact TEXT,
    estimated_fix_cost NUMERIC(12,2),
    priority VARCHAR(50),
    owner VARCHAR(100),
    plan_date DATE,
    status VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE software_audit (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(100),
    entity_id UUID,
    action VARCHAR(20),
    old_values JSONB,
    new_values JSONB,
    changed_by VARCHAR(100),
    changed_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE workflow_instance (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    workflow_type VARCHAR(100),
    status VARCHAR(50),
    current_stage VARCHAR(100),
    started_by VARCHAR(100),
    started_date TIMESTAMP,
    completed_date TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE workflow_task (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    workflow_instance_id UUID NOT NULL REFERENCES workflow_instance(id),
    task_name VARCHAR(200),
    assigned_role VARCHAR(100),
    assigned_user_id UUID REFERENCES users(id),
    status VARCHAR(50),
    due_date TIMESTAMP,
    completed_date TIMESTAMP,
    comments TEXT,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE TABLE analysis_design (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    category VARCHAR(20) NOT NULL,
    content TEXT,
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP,
    CONSTRAINT uq_analysis_design_software_category UNIQUE (software_id, category)
);

CREATE TABLE analysis_design_document (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    software_id UUID NOT NULL REFERENCES software(id),
    category VARCHAR(20) NOT NULL,
    document_id UUID NOT NULL REFERENCES software_document(id),
    created_by VARCHAR(100),
    created_date TIMESTAMP,
    last_modified_by VARCHAR(100),
    last_modified_date TIMESTAMP
);

CREATE INDEX idx_software_code ON software(code);
CREATE INDEX idx_software_status ON software(lifecycle_status);
CREATE INDEX idx_software_unit ON software(owner_unit);
CREATE INDEX idx_checklist_instance_software ON checklist_instance(software_id);
CREATE INDEX idx_checklist_response_instance ON checklist_response(instance_id);
CREATE INDEX idx_software_technology_soft ON software_technology(software_id);
CREATE INDEX idx_audit_entity ON software_audit(entity_type, entity_id);
CREATE INDEX idx_document_version_document ON document_version(document_id);
CREATE INDEX idx_document_version_active ON document_version(is_active);
CREATE INDEX idx_software_version_software ON software_version(software_id);
CREATE INDEX idx_document_software ON software_document(software_id);
CREATE INDEX idx_software_environment_software ON software_environment(software_id);
CREATE INDEX idx_analysis_design_software ON analysis_design(software_id);
CREATE INDEX idx_checklist_template_version_template ON checklist_template_version(template_id);
