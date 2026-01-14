-- ============================================================================
-- EXCELLENCE PERFORMANCE MANAGEMENT - UNIFIED DATABASE SCHEMA
-- Version: 8.1.0 | PostgreSQL 16
-- Phases: 1-4 Combined (Epics 1-7, 10-14)
-- ============================================================================

-- ============================================================================
-- EXTENSIONS ET CONFIGURATION
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";
CREATE EXTENSION IF NOT EXISTS "unaccent";
CREATE EXTENSION IF NOT EXISTS "btree_gin";
CREATE EXTENSION IF NOT EXISTS "ltree";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Configuration Full-Text Search français
CREATE TEXT SEARCH CONFIGURATION IF NOT EXISTS french_unaccent (COPY = french);
ALTER TEXT SEARCH CONFIGURATION french_unaccent
    ALTER MAPPING FOR hword, hword_part, word WITH unaccent, french_stem;

-- ============================================================================
-- PHASE 1: TABLES SYSTÈME ET FONDATIONS
-- ============================================================================

-- Rôles système
CREATE TABLE IF NOT EXISTS sys_role (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    permissions JSONB DEFAULT '[]'::jsonb,
    is_system BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Départements
CREATE TABLE IF NOT EXISTS department (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    parent_id UUID REFERENCES department(id),
    path ltree,
    manager_id UUID,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_department_path ON department USING GIST (path);
CREATE INDEX IF NOT EXISTS idx_department_parent ON department(parent_id);

-- Employés
CREATE TABLE IF NOT EXISTS employee (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_number VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    job_title VARCHAR(150),
    department_id UUID REFERENCES department(id),
    manager_id UUID REFERENCES employee(id),
    hire_date DATE,
    birth_date DATE,
    employment_status VARCHAR(20) DEFAULT 'ACTIVE',
    contract_type VARCHAR(20),
    odoo_employee_id INTEGER UNIQUE,
    ldap_dn VARCHAR(500),
    photo_url VARCHAR(500),
    phone VARCHAR(30),
    locale VARCHAR(10) DEFAULT 'fr',
    timezone VARCHAR(50) DEFAULT 'Europe/Paris',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    search_vector tsvector GENERATED ALWAYS AS (
        setweight(to_tsvector('french_unaccent', coalesce(first_name, '')), 'A') ||
        setweight(to_tsvector('french_unaccent', coalesce(last_name, '')), 'A') ||
        setweight(to_tsvector('french_unaccent', coalesce(email, '')), 'B') ||
        setweight(to_tsvector('french_unaccent', coalesce(job_title, '')), 'C')
    ) STORED
);

CREATE INDEX IF NOT EXISTS idx_employee_search ON employee USING GIN(search_vector);
CREATE INDEX IF NOT EXISTS idx_employee_trgm_name ON employee USING GIN((first_name || ' ' || last_name) gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_employee_department ON employee(department_id);
CREATE INDEX IF NOT EXISTS idx_employee_manager ON employee(manager_id);
CREATE INDEX IF NOT EXISTS idx_employee_odoo ON employee(odoo_employee_id);

-- Utilisateurs système
CREATE TABLE IF NOT EXISTS sys_user (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID UNIQUE REFERENCES employee(id) ON DELETE CASCADE,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255),
    auth_provider VARCHAR(20) DEFAULT 'LOCAL',
    last_login TIMESTAMP WITH TIME ZONE,
    failed_login_attempts INTEGER DEFAULT 0,
    locked_until TIMESTAMP WITH TIME ZONE,
    password_changed_at TIMESTAMP WITH TIME ZONE,
    must_change_password BOOLEAN DEFAULT FALSE,
    refresh_token_hash VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_user_employee ON sys_user(employee_id);
CREATE INDEX IF NOT EXISTS idx_user_username ON sys_user(username);

-- Association utilisateurs-rôles
CREATE TABLE IF NOT EXISTS sys_user_role (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES sys_user(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES sys_role(id) ON DELETE CASCADE,
    granted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    granted_by UUID REFERENCES sys_user(id),
    valid_from DATE DEFAULT CURRENT_DATE,
    valid_until DATE,
    UNIQUE(user_id, role_id)
);

-- ============================================================================
-- EPIC 1: RÉFÉRENTIEL DE COMPÉTENCES
-- ============================================================================

-- Catégories de compétences
CREATE TABLE IF NOT EXISTS competency_category (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    color VARCHAR(7) DEFAULT '#3B82F6',
    icon VARCHAR(50),
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Domaines de compétences
CREATE TABLE IF NOT EXISTS competency_domain (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    category_id UUID NOT NULL REFERENCES competency_category(id),
    parent_id UUID REFERENCES competency_domain(id),
    path ltree,
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_domain_category ON competency_domain(category_id);
CREATE INDEX IF NOT EXISTS idx_domain_path ON competency_domain USING GIST(path);

-- Compétences
CREATE TABLE IF NOT EXISTS competency (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    domain_id UUID NOT NULL REFERENCES competency_domain(id),
    is_critical BOOLEAN DEFAULT FALSE,
    is_rare BOOLEAN DEFAULT FALSE,
    complexity_level INTEGER CHECK (complexity_level BETWEEN 1 AND 5),
    version INTEGER DEFAULT 1,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    effective_date DATE DEFAULT CURRENT_DATE,
    deprecated_date DATE,
    created_by UUID REFERENCES employee(id),
    updated_by UUID REFERENCES employee(id),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    search_vector tsvector GENERATED ALWAYS AS (
        setweight(to_tsvector('french_unaccent', coalesce(code, '')), 'A') ||
        setweight(to_tsvector('french_unaccent', coalesce(name, '')), 'A') ||
        setweight(to_tsvector('french_unaccent', coalesce(description, '')), 'B')
    ) STORED
);

CREATE INDEX IF NOT EXISTS idx_competency_search ON competency USING GIN(search_vector);
CREATE INDEX IF NOT EXISTS idx_competency_trgm ON competency USING GIN(name gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_competency_domain ON competency(domain_id);
CREATE INDEX IF NOT EXISTS idx_competency_status ON competency(status) WHERE status = 'ACTIVE';
CREATE INDEX IF NOT EXISTS idx_competency_critical ON competency(is_critical) WHERE is_critical = TRUE;

-- Niveaux de compétence
CREATE TABLE IF NOT EXISTS competency_level (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    competency_id UUID NOT NULL REFERENCES competency(id) ON DELETE CASCADE,
    level INTEGER NOT NULL CHECK (level BETWEEN 1 AND 5),
    label VARCHAR(50) NOT NULL,
    description TEXT,
    observable_behaviors TEXT[],
    evaluation_criteria TEXT[],
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(competency_id, level)
);

CREATE INDEX IF NOT EXISTS idx_level_competency ON competency_level(competency_id);

-- ============================================================================
-- EPIC 11: INTÉGRATION ODOO / TIMESHEET
-- ============================================================================

-- Configuration mapping tags Odoo -> Compétences
CREATE TABLE IF NOT EXISTS tag_competency_mapping (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    odoo_tag_id INTEGER NOT NULL,
    odoo_tag_name VARCHAR(200) NOT NULL,
    competency_id UUID NOT NULL REFERENCES competency(id),
    confidence_score DECIMAL(3,2) DEFAULT 1.0,
    is_auto_mapped BOOLEAN DEFAULT FALSE,
    validated_by UUID REFERENCES employee(id),
    validated_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(odoo_tag_id, competency_id)
);

CREATE INDEX IF NOT EXISTS idx_mapping_tag ON tag_competency_mapping(odoo_tag_id);
CREATE INDEX IF NOT EXISTS idx_mapping_competency ON tag_competency_mapping(competency_id);

-- Import Timesheets Odoo
CREATE TABLE IF NOT EXISTS odoo_timesheet (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    odoo_id INTEGER NOT NULL UNIQUE,
    employee_id UUID NOT NULL REFERENCES employee(id),
    project_id INTEGER,
    project_name VARCHAR(200),
    task_id INTEGER,
    task_name VARCHAR(200),
    tag_id INTEGER,
    tag_name VARCHAR(200),
    date DATE NOT NULL,
    hours DECIMAL(5,2) NOT NULL,
    description TEXT,
    imported_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_processed BOOLEAN DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_timesheet_employee ON odoo_timesheet(employee_id);
CREATE INDEX IF NOT EXISTS idx_timesheet_date ON odoo_timesheet(date);
CREATE INDEX IF NOT EXISTS idx_timesheet_tag ON odoo_timesheet(tag_id);

-- Mapping activités internes
CREATE TABLE IF NOT EXISTS internal_activity_mapping (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pattern VARCHAR(200) NOT NULL,
    activity_type VARCHAR(30) NOT NULL,
    impact_coefficient DECIMAL(3,2) DEFAULT 1.0,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Historique des imports
CREATE TABLE IF NOT EXISTS odoo_import_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    import_type VARCHAR(50) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(20) NOT NULL DEFAULT 'RUNNING',
    records_processed INTEGER DEFAULT 0,
    records_created INTEGER DEFAULT 0,
    records_updated INTEGER DEFAULT 0,
    records_failed INTEGER DEFAULT 0,
    error_details JSONB,
    import_params JSONB,
    CONSTRAINT chk_import_status CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED'))
);

CREATE INDEX IF NOT EXISTS idx_import_history_type ON odoo_import_history(import_type, started_at DESC);

-- Paramètres système
CREATE TABLE IF NOT EXISTS sys_parameter (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    category VARCHAR(50) NOT NULL,
    key VARCHAR(100) NOT NULL,
    value TEXT NOT NULL,
    value_type VARCHAR(20) DEFAULT 'STRING',
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(category, key)
);

-- Jobs asynchrones
CREATE TABLE IF NOT EXISTS async_job (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    payload JSONB,
    result JSONB,
    error_message TEXT,
    priority INTEGER DEFAULT 5,
    attempts INTEGER DEFAULT 0,
    max_attempts INTEGER DEFAULT 3,
    scheduled_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_job_status ON async_job(status, priority, scheduled_at);
CREATE INDEX IF NOT EXISTS idx_job_type ON async_job(job_type);

-- Audit log
CREATE TABLE IF NOT EXISTS audit_log (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    table_name VARCHAR(100) NOT NULL,
    record_id UUID NOT NULL,
    action VARCHAR(20) NOT NULL,
    old_values JSONB,
    new_values JSONB,
    changed_by UUID,
    changed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ip_address INET,
    user_agent TEXT
);

CREATE INDEX IF NOT EXISTS idx_audit_table ON audit_log(table_name, record_id);
CREATE INDEX IF NOT EXISTS idx_audit_date ON audit_log(changed_at);
