-- ============================================================================
-- EPM UNIFIED SCHEMA - PHASE 4: PDI, MOBILITÉ, REVUE TALENTS, RAM
-- Epics 5, 6, 7, 14
-- ============================================================================

-- ============================================================================
-- EPIC 5: PLAN DE DÉVELOPPEMENT INDIVIDUEL (PDI)
-- ============================================================================

-- Types ENUM pour PDI
DO $$ BEGIN
    CREATE TYPE pdi_status AS ENUM (
        'DRAFT', 'PENDING_VALIDATION', 'VALIDATED', 'IN_PROGRESS', 'COMPLETED', 'ARCHIVED'
    );
EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN
    CREATE TYPE pdi_action_type AS ENUM (
        'FORMATION', 'MENTORING', 'COACHING', 'PROJECT', 'CERTIFICATION', 
        'SELF_LEARNING', 'CONFERENCE', 'SHADOWING', 'OTHER'
    );
EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN
    CREATE TYPE pdi_action_status AS ENUM (
        'NOT_STARTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'
    );
EXCEPTION WHEN duplicate_object THEN null; END $$;

-- Plans de développement
CREATE TABLE IF NOT EXISTS development_plan (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(50) UNIQUE NOT NULL,
    employee_id UUID NOT NULL REFERENCES employee(id),
    title VARCHAR(100) NOT NULL,
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status pdi_status DEFAULT 'DRAFT',
    interview_id UUID REFERENCES interview(id),
    created_by UUID NOT NULL REFERENCES employee(id),
    validated_by UUID REFERENCES employee(id),
    validated_at TIMESTAMP WITH TIME ZONE,
    validation_comment TEXT,
    total_budget DECIMAL(12,2) DEFAULT 0,
    approved_budget DECIMAL(12,2),
    budget_validated_by UUID REFERENCES employee(id),
    version INT DEFAULT 1,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_pdi_dates CHECK (end_date > start_date),
    CONSTRAINT chk_pdi_duration CHECK (end_date - start_date BETWEEN 180 AND 730)
);

CREATE INDEX IF NOT EXISTS idx_pdi_employee ON development_plan(employee_id);
CREATE INDEX IF NOT EXISTS idx_pdi_status ON development_plan(status);
CREATE INDEX IF NOT EXISTS idx_pdi_dates ON development_plan(start_date, end_date);

-- Actions de développement
CREATE TABLE IF NOT EXISTS development_action (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_id UUID NOT NULL REFERENCES development_plan(id) ON DELETE CASCADE,
    action_type pdi_action_type NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    target_competency_id UUID REFERENCES competency(id),
    target_level INT CHECK (target_level BETWEEN 1 AND 5),
    start_date DATE,
    due_date DATE,
    completed_date DATE,
    status pdi_action_status DEFAULT 'NOT_STARTED',
    progress_percent INT DEFAULT 0 CHECK (progress_percent BETWEEN 0 AND 100),
    estimated_cost DECIMAL(10,2) DEFAULT 0,
    actual_cost DECIMAL(10,2),
    training_catalog_id UUID,
    training_request_id UUID,
    provider VARCHAR(200),
    location VARCHAR(200),
    duration_hours INT,
    notes TEXT,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_pdi_actions_plan ON development_action(plan_id);
CREATE INDEX IF NOT EXISTS idx_pdi_actions_status ON development_action(status);

-- Objectifs de développement
CREATE TABLE IF NOT EXISTS development_objective (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_id UUID NOT NULL REFERENCES development_plan(id) ON DELETE CASCADE,
    competency_id UUID REFERENCES competency(id),
    current_level INT CHECK (current_level BETWEEN 0 AND 5),
    target_level INT NOT NULL CHECK (target_level BETWEEN 1 AND 5),
    priority INT DEFAULT 1 CHECK (priority BETWEEN 1 AND 5),
    is_from_gap_analysis BOOLEAN DEFAULT FALSE,
    is_from_ladder BOOLEAN DEFAULT FALSE,
    career_ladder_step_id UUID REFERENCES career_ladder_step(id),
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_pdi_objectives_plan ON development_objective(plan_id);

-- Rappels PDI
CREATE TABLE IF NOT EXISTS pdi_reminder (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_id UUID NOT NULL REFERENCES development_plan(id) ON DELETE CASCADE,
    reminder_type VARCHAR(50) NOT NULL,
    scheduled_date DATE NOT NULL,
    sent_at TIMESTAMP WITH TIME ZONE,
    recipient_id UUID NOT NULL REFERENCES employee(id),
    message TEXT,
    is_sent BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- EPIC 6: MOBILITÉ INTERNE
-- ============================================================================

-- Types ENUM pour Mobilité
DO $$ BEGIN
    CREATE TYPE job_posting_status AS ENUM (
        'DRAFT', 'PENDING_VALIDATION', 'PUBLISHED', 'IN_SELECTION', 'FILLED', 'CLOSED', 'CANCELLED'
    );
EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN
    CREATE TYPE job_posting_visibility AS ENUM ('ALL', 'DEPARTMENT', 'INVITATION');
EXCEPTION WHEN duplicate_object THEN null; END $$;

DO $$ BEGIN
    CREATE TYPE job_application_status AS ENUM (
        'SUBMITTED', 'PRESELECTED', 'INTERVIEW_SCHEDULED', 'INTERVIEW_DONE', 'ACCEPTED', 'REJECTED', 'WITHDRAWN'
    );
EXCEPTION WHEN duplicate_object THEN null; END $$;

-- Postes internes
CREATE TABLE IF NOT EXISTS internal_job_posting (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(50) UNIQUE NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    department_id UUID NOT NULL REFERENCES department(id),
    location VARCHAR(200),
    contract_type VARCHAR(50),
    job_profile_id UUID,
    visibility job_posting_visibility DEFAULT 'ALL',
    target_department_id UUID REFERENCES department(id),
    application_deadline DATE NOT NULL,
    status job_posting_status DEFAULT 'DRAFT',
    hiring_manager_id UUID NOT NULL REFERENCES employee(id),
    hr_referent_id UUID REFERENCES employee(id),
    min_adequacy_score INT DEFAULT 70,
    published_at TIMESTAMP WITH TIME ZONE,
    closed_at TIMESTAMP WITH TIME ZONE,
    closed_reason VARCHAR(500),
    created_by UUID NOT NULL REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_job_posting_status ON internal_job_posting(status);
CREATE INDEX IF NOT EXISTS idx_job_posting_dept ON internal_job_posting(department_id);

-- Compétences requises pour poste
CREATE TABLE IF NOT EXISTS job_posting_skill (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_posting_id UUID NOT NULL REFERENCES internal_job_posting(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL REFERENCES competency(id),
    required_level INT NOT NULL CHECK (required_level BETWEEN 1 AND 5),
    is_mandatory BOOLEAN DEFAULT FALSE,
    weight DECIMAL(3,2) DEFAULT 1.0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(job_posting_id, competency_id)
);

CREATE INDEX IF NOT EXISTS idx_posting_skill_job ON job_posting_skill(job_posting_id);

-- Candidatures internes
CREATE TABLE IF NOT EXISTS job_application (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_posting_id UUID NOT NULL REFERENCES internal_job_posting(id),
    applicant_id UUID NOT NULL REFERENCES employee(id),
    status job_application_status DEFAULT 'SUBMITTED',
    motivation_letter TEXT,
    adequacy_score DECIMAL(5,2),
    adequacy_details JSONB,
    meets_mandatory_skills BOOLEAN,
    submitted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_status_change TIMESTAMP WITH TIME ZONE,
    decision_date DATE,
    decision_reason TEXT,
    manager_approval BOOLEAN,
    manager_approval_date DATE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(job_posting_id, applicant_id)
);

CREATE INDEX IF NOT EXISTS idx_application_job ON job_application(job_posting_id);
CREATE INDEX IF NOT EXISTS idx_application_applicant ON job_application(applicant_id);
CREATE INDEX IF NOT EXISTS idx_application_status ON job_application(status);

-- Notes d'entretien mobilité
CREATE TABLE IF NOT EXISTS application_interview_note (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    application_id UUID NOT NULL REFERENCES job_application(id) ON DELETE CASCADE,
    interviewer_id UUID NOT NULL REFERENCES employee(id),
    interview_date DATE NOT NULL,
    overall_rating INT CHECK (overall_rating BETWEEN 1 AND 5),
    strengths TEXT,
    weaknesses TEXT,
    recommendation VARCHAR(20) CHECK (recommendation IN ('STRONG_YES', 'YES', 'MAYBE', 'NO', 'STRONG_NO')),
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- EPIC 7: REVUE DES TALENTS
-- ============================================================================

-- Types ENUM pour Revue Talents
DO $$ BEGIN
    CREATE TYPE nine_box_position AS ENUM (
        'TOP_LEFT', 'TOP_CENTER', 'TOP_RIGHT',
        'MIDDLE_LEFT', 'MIDDLE_CENTER', 'MIDDLE_RIGHT',
        'BOTTOM_LEFT', 'BOTTOM_CENTER', 'BOTTOM_RIGHT'
    );
EXCEPTION WHEN duplicate_object THEN null; END $$;

-- Campagnes de revue des talents
CREATE TABLE IF NOT EXISTS talent_review_campaign (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    year INTEGER NOT NULL,
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'IN_PROGRESS', 'CALIBRATION', 'COMPLETED', 'ARCHIVED')),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    calibration_date DATE,
    scope_departments UUID[],
    performance_scale_max INT DEFAULT 5,
    potential_scale_max INT DEFAULT 5,
    potential_criteria JSONB,
    created_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tr_campaign_year ON talent_review_campaign(year);
CREATE INDEX IF NOT EXISTS idx_tr_campaign_status ON talent_review_campaign(status);

-- Évaluations talent
CREATE TABLE IF NOT EXISTS talent_review_assessment (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    campaign_id UUID NOT NULL REFERENCES talent_review_campaign(id),
    employee_id UUID NOT NULL REFERENCES employee(id),
    assessor_id UUID NOT NULL REFERENCES employee(id),
    performance_score DECIMAL(3,2) NOT NULL,
    potential_score DECIMAL(3,2) NOT NULL,
    nine_box_position nine_box_position NOT NULL,
    performance_comment TEXT,
    potential_comment TEXT,
    overall_comment TEXT,
    strengths TEXT[],
    development_areas TEXT[],
    career_aspiration TEXT,
    flight_risk VARCHAR(20) CHECK (flight_risk IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    retention_priority VARCHAR(20) CHECK (retention_priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    is_calibrated BOOLEAN DEFAULT FALSE,
    calibrated_by UUID REFERENCES employee(id),
    calibrated_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'SUBMITTED', 'VALIDATED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(campaign_id, employee_id)
);

CREATE INDEX IF NOT EXISTS idx_tr_assessment_campaign ON talent_review_assessment(campaign_id);
CREATE INDEX IF NOT EXISTS idx_tr_assessment_employee ON talent_review_assessment(employee_id);
CREATE INDEX IF NOT EXISTS idx_tr_assessment_9box ON talent_review_assessment(nine_box_position);

-- Historique position 9-box
CREATE TABLE IF NOT EXISTS nine_box_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id),
    campaign_id UUID NOT NULL REFERENCES talent_review_campaign(id),
    position nine_box_position NOT NULL,
    performance_score DECIMAL(3,2),
    potential_score DECIMAL(3,2),
    recorded_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_9box_history_employee ON nine_box_history(employee_id);

-- ============================================================================
-- EPIC 14: RISK ASSESSMENT MATRIX (RAM)
-- ============================================================================

-- Matrices de risques
CREATE TABLE IF NOT EXISTS risk_assessment_matrix (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    scope_type VARCHAR(20) DEFAULT 'COMPANY' CHECK (scope_type IN ('COMPANY', 'DEPARTMENT', 'FILIERE')),
    scope_department_id UUID REFERENCES department(id),
    scope_filiere_id UUID REFERENCES career_filiere(id),
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'ARCHIVED')),
    version INT DEFAULT 1,
    last_calculated_at TIMESTAMP WITH TIME ZONE,
    created_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ram_status ON risk_assessment_matrix(status);

-- Évaluations de risques par compétence
CREATE TABLE IF NOT EXISTS risk_assessment (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    matrix_id UUID NOT NULL REFERENCES risk_assessment_matrix(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL REFERENCES competency(id),
    
    -- Indicateurs de risque
    hhi_index DECIMAL(4,3) DEFAULT 0,
    holder_count INT DEFAULT 0,
    expert_count INT DEFAULT 0,
    average_age DECIMAL(4,1),
    retirement_risk_count INT DEFAULT 0,
    turnover_risk_count INT DEFAULT 0,
    
    -- Scores
    concentration_score DECIMAL(5,2) DEFAULT 0,
    criticality_score DECIMAL(5,2) DEFAULT 0,
    vulnerability_score DECIMAL(5,2) DEFAULT 0,
    overall_risk_score DECIMAL(5,2) DEFAULT 0,
    
    -- Classification
    risk_level VARCHAR(20) DEFAULT 'LOW' CHECK (risk_level IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    
    -- Actions
    requires_mitigation BOOLEAN DEFAULT FALSE,
    mitigation_priority INT,
    
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(matrix_id, competency_id)
);

CREATE INDEX IF NOT EXISTS idx_risk_matrix ON risk_assessment(matrix_id);
CREATE INDEX IF NOT EXISTS idx_risk_competency ON risk_assessment(competency_id);
CREATE INDEX IF NOT EXISTS idx_risk_level ON risk_assessment(risk_level);

-- Plans de mitigation
CREATE TABLE IF NOT EXISTS mitigation_plan (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    risk_assessment_id UUID NOT NULL REFERENCES risk_assessment(id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'APPROVED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    priority VARCHAR(20) DEFAULT 'MEDIUM' CHECK (priority IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    start_date DATE,
    target_date DATE,
    completed_date DATE,
    estimated_budget DECIMAL(12,2),
    actual_budget DECIMAL(12,2),
    owner_id UUID REFERENCES employee(id),
    approved_by UUID REFERENCES employee(id),
    approved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_mitigation_risk ON mitigation_plan(risk_assessment_id);
CREATE INDEX IF NOT EXISTS idx_mitigation_status ON mitigation_plan(status);

-- Actions de mitigation
CREATE TABLE IF NOT EXISTS mitigation_action (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    plan_id UUID NOT NULL REFERENCES mitigation_plan(id) ON DELETE CASCADE,
    action_type VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    target_employee_count INT,
    target_competency_level INT,
    status VARCHAR(20) DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    due_date DATE,
    completed_date DATE,
    notes TEXT,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_mit_action_plan ON mitigation_action(plan_id);

-- Alertes RAM
CREATE TABLE IF NOT EXISTS ram_alert (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    matrix_id UUID NOT NULL REFERENCES risk_assessment_matrix(id),
    competency_id UUID NOT NULL REFERENCES competency(id),
    alert_type VARCHAR(30) NOT NULL,
    severity VARCHAR(20) DEFAULT 'WARNING' CHECK (severity IN ('CRITICAL', 'WARNING', 'INFO')),
    message TEXT NOT NULL,
    details JSONB,
    status VARCHAR(20) DEFAULT 'NEW' CHECK (status IN ('NEW', 'ACKNOWLEDGED', 'RESOLVED', 'DISMISSED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE,
    resolved_by UUID REFERENCES employee(id)
);

CREATE INDEX IF NOT EXISTS idx_ram_alert_matrix ON ram_alert(matrix_id);
CREATE INDEX IF NOT EXISTS idx_ram_alert_status ON ram_alert(status);

-- Configuration système
CREATE TABLE IF NOT EXISTS system_config (
    key VARCHAR(100) PRIMARY KEY,
    value TEXT NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Données de référence
CREATE TABLE IF NOT EXISTS reference_data (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    type VARCHAR(50) NOT NULL,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    metadata JSONB,
    sort_order INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(type, code)
);

CREATE INDEX IF NOT EXISTS idx_ref_data_type ON reference_data(type);
