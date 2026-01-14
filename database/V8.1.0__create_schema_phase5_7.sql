-- ============================================================================
-- EPM Backend Phase 5-7 - Database Schema
-- Version 8.1 - PostgreSQL 16
-- ============================================================================

-- Enable extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";
CREATE EXTENSION IF NOT EXISTS "unaccent";
CREATE EXTENSION IF NOT EXISTS "btree_gin";
CREATE EXTENSION IF NOT EXISTS "ltree";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================================
-- SCHEMA: workflow (Epic 15)
-- ============================================================================
CREATE SCHEMA IF NOT EXISTS workflow;

-- Workflow Configuration (US-WH-002)
CREATE TABLE workflow.workflow_configuration (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    matrix_type VARCHAR(30) NOT NULL,
    config_name VARCHAR(100) NOT NULL,
    description TEXT,
    config_version INTEGER NOT NULL,
    number_of_levels INTEGER NOT NULL,
    step_definitions JSONB NOT NULL,
    conditional_rules JSONB,
    default_deadline_days INTEGER NOT NULL DEFAULT 30,
    reminder_days_before INTEGER DEFAULT 3,
    escalation_days INTEGER DEFAULT 7,
    scope VARCHAR(50),
    department_id UUID,
    is_active BOOLEAN DEFAULT FALSE,
    effective_from TIMESTAMP,
    effective_to TIMESTAMP,
    created_by UUID,
    approved_by UUID,
    approved_at TIMESTAMP,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP,
    CONSTRAINT uk_config_matrix_version UNIQUE (matrix_type, config_version)
);

-- Workflow Instance (US-WH-001)
CREATE TABLE workflow.workflow_instance (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    workflow_code VARCHAR(50) NOT NULL UNIQUE,
    matrix_type VARCHAR(30) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    current_level INTEGER,
    max_levels INTEGER NOT NULL,
    initiated_by UUID NOT NULL,
    initiated_at TIMESTAMP NOT NULL,
    current_validator_id UUID,
    department_id UUID,
    deadline TIMESTAMP,
    completed_at TIMESTAMP,
    last_reminder_sent_at TIMESTAMP,
    reminder_count INTEGER DEFAULT 0,
    is_escalated BOOLEAN DEFAULT FALSE,
    metadata JSONB,
    configuration_id UUID REFERENCES workflow.workflow_configuration(id),
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Workflow Step
CREATE TABLE workflow.workflow_step (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    workflow_instance_id UUID NOT NULL REFERENCES workflow.workflow_instance(id) ON DELETE CASCADE,
    level INTEGER NOT NULL,
    step_name VARCHAR(100) NOT NULL,
    validator_role VARCHAR(50) NOT NULL,
    validator_id UUID,
    validator_name VARCHAR(200),
    status VARCHAR(20) NOT NULL,
    is_optional BOOLEAN DEFAULT FALSE,
    skip_condition VARCHAR(500),
    deadline_days INTEGER,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    comment TEXT,
    delegated_to UUID,
    delegation_id UUID,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Workflow History / Audit Trail (US-WH-004, US-WH-005)
CREATE TABLE workflow.workflow_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    workflow_instance_id UUID NOT NULL REFERENCES workflow.workflow_instance(id) ON DELETE CASCADE,
    action VARCHAR(20) NOT NULL,
    previous_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    actor_id UUID NOT NULL,
    actor_name VARCHAR(200),
    actor_role VARCHAR(50),
    action_date TIMESTAMP NOT NULL,
    comment TEXT,
    validation_level INTEGER,
    session_id UUID,
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    previous_values JSONB,
    new_values JSONB,
    changed_fields JSONB,
    delegated_from UUID,
    is_delegated_action BOOLEAN DEFAULT FALSE
);

-- Workflow Delegation (US-WH-006)
CREATE TABLE workflow.workflow_delegation (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    delegator_id UUID NOT NULL,
    delegator_name VARCHAR(200),
    delegate_id UUID NOT NULL,
    delegate_name VARCHAR(200),
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    scope VARCHAR(20) NOT NULL,
    matrix_type VARCHAR(30),
    department_id UUID,
    reason TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    revoked_at TIMESTAMP,
    revoked_by UUID,
    revocation_reason TEXT,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Indexes for workflow schema
CREATE INDEX idx_workflow_status ON workflow.workflow_instance(status);
CREATE INDEX idx_workflow_entity ON workflow.workflow_instance(entity_type, entity_id);
CREATE INDEX idx_workflow_initiator ON workflow.workflow_instance(initiated_by);
CREATE INDEX idx_workflow_current_validator ON workflow.workflow_instance(current_validator_id);
CREATE INDEX idx_config_matrix_type ON workflow.workflow_configuration(matrix_type);
CREATE INDEX idx_config_active ON workflow.workflow_configuration(is_active);
CREATE INDEX idx_history_workflow ON workflow.workflow_history(workflow_instance_id);
CREATE INDEX idx_history_actor ON workflow.workflow_history(actor_id);
CREATE INDEX idx_history_date ON workflow.workflow_history(action_date);
CREATE INDEX idx_delegation_delegator ON workflow.workflow_delegation(delegator_id);
CREATE INDEX idx_delegation_delegate ON workflow.workflow_delegation(delegate_id);
CREATE INDEX idx_delegation_period ON workflow.workflow_delegation(start_date, end_date);

-- ============================================================================
-- SCHEMA: evaluation (Epic 16)
-- ============================================================================
CREATE SCHEMA IF NOT EXISTS evaluation;

-- Individual Evaluation (US-EMI-001)
CREATE TABLE evaluation.individual_evaluation (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    evaluation_code VARCHAR(50) NOT NULL UNIQUE,
    employee_id UUID NOT NULL,
    employee_name VARCHAR(200),
    manager_id UUID NOT NULL,
    manager_name VARCHAR(200),
    ladder_step_id UUID NOT NULL,
    ladder_step_name VARCHAR(100),
    career_ladder_id UUID,
    career_ladder_name VARCHAR(100),
    status VARCHAR(30) NOT NULL,
    department_id UUID,
    department_name VARCHAR(100),
    initiated_at TIMESTAMP NOT NULL,
    self_eval_deadline TIMESTAMP,
    self_eval_submitted_at TIMESTAMP,
    mgr_eval_deadline TIMESTAMP,
    mgr_eval_submitted_at TIMESTAMP,
    comparison_completed_at TIMESTAMP,
    validated_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    cancellation_reason TEXT,
    global_comment TEXT,
    manager_comment TEXT,
    employee_comment TEXT,
    has_critical_gap BOOLEAN DEFAULT FALSE,
    max_gap_detected INTEGER,
    summary_stats JSONB,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Evaluation Detail (US-EMI-002, US-EMI-003)
CREATE TABLE evaluation.evaluation_detail (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    evaluation_id UUID NOT NULL REFERENCES evaluation.individual_evaluation(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL,
    competency_name VARCHAR(200) NOT NULL,
    competency_category VARCHAR(50),
    required_level INTEGER NOT NULL,
    is_mandatory BOOLEAN DEFAULT FALSE,
    self_eval_level INTEGER,
    self_eval_comment TEXT,
    self_eval_date TIMESTAMP,
    manager_eval_level INTEGER,
    manager_eval_comment TEXT,
    manager_eval_date TIMESTAMP,
    final_level INTEGER,
    gap INTEGER,
    has_critical_gap BOOLEAN DEFAULT FALSE,
    consolidation_comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Evaluation Alert (US-EMI-007)
CREATE TABLE evaluation.evaluation_alert (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    evaluation_id UUID NOT NULL REFERENCES evaluation.individual_evaluation(id) ON DELETE CASCADE,
    detail_id UUID REFERENCES evaluation.evaluation_detail(id),
    alert_type VARCHAR(30) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    employee_id UUID NOT NULL,
    employee_name VARCHAR(200),
    competency_name VARCHAR(200),
    self_level INTEGER,
    manager_level INTEGER,
    gap_size INTEGER,
    assigned_to UUID,
    status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    resolved_at TIMESTAMP,
    resolved_by UUID,
    resolution_comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Indexes for evaluation schema
CREATE INDEX idx_eval_employee ON evaluation.individual_evaluation(employee_id);
CREATE INDEX idx_eval_manager ON evaluation.individual_evaluation(manager_id);
CREATE INDEX idx_eval_status ON evaluation.individual_evaluation(status);
CREATE INDEX idx_eval_ladder_step ON evaluation.individual_evaluation(ladder_step_id);
CREATE INDEX idx_detail_evaluation ON evaluation.evaluation_detail(evaluation_id);
CREATE INDEX idx_alert_evaluation ON evaluation.evaluation_alert(evaluation_id);
CREATE INDEX idx_alert_status ON evaluation.evaluation_alert(status);

-- ============================================================================
-- SCHEMA: promotion (Epic 17)
-- ============================================================================
CREATE SCHEMA IF NOT EXISTS promotion;

-- Step Promotion (US-PSL-001 to US-PSL-005)
CREATE TABLE promotion.step_promotion (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    promotion_code VARCHAR(50) NOT NULL UNIQUE,
    employee_id UUID NOT NULL,
    employee_name VARCHAR(200),
    ladder_id UUID NOT NULL,
    ladder_name VARCHAR(100),
    source_step_id UUID NOT NULL,
    source_step_name VARCHAR(100),
    target_step_id UUID NOT NULL,
    target_step_name VARCHAR(100),
    evaluation_id UUID,
    proposed_by UUID NOT NULL,
    proposed_by_name VARCHAR(200),
    proposed_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    gap_count INTEGER NOT NULL,
    adequacy_score DECIMAL(5,2) NOT NULL,
    gap_details JSONB,
    block_reason TEXT,
    validated_by UUID,
    validated_at TIMESTAMP,
    completed_at TIMESTAMP,
    department_id UUID,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Promotion Objective (US-PSL-006)
CREATE TABLE promotion.promotion_objective (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    promotion_id UUID NOT NULL REFERENCES promotion.step_promotion(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL,
    competency_name VARCHAR(200),
    current_level INTEGER NOT NULL,
    target_level INTEGER NOT NULL,
    gap INTEGER NOT NULL,
    objective_title VARCHAR(300) NOT NULL,
    objective_description TEXT,
    target_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    achieved_at TIMESTAMP,
    achievement_comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Indexes for promotion schema
CREATE INDEX idx_promo_employee ON promotion.step_promotion(employee_id);
CREATE INDEX idx_promo_status ON promotion.step_promotion(status);
CREATE INDEX idx_promo_ladder ON promotion.step_promotion(ladder_id);
CREATE INDEX idx_promo_proposed_by ON promotion.step_promotion(proposed_by);
CREATE INDEX idx_promo_obj_promotion ON promotion.promotion_objective(promotion_id);

-- ============================================================================
-- SCHEMA: production (Epic 18)
-- ============================================================================
CREATE SCHEMA IF NOT EXISTS production;

-- CRMA (US-PM-001)
CREATE TABLE production.crma (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    crma_code VARCHAR(50) NOT NULL UNIQUE,
    period VARCHAR(7) NOT NULL, -- YYYY-MM format
    scope VARCHAR(20) NOT NULL,
    department_id UUID,
    department_name VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    -- Capacity metrics
    gross_capacity_hours DECIMAL(10,2),
    gross_capacity_days DECIMAL(10,2),
    net_capacity_hours DECIMAL(10,2),
    net_capacity_days DECIMAL(10,2),
    working_days INTEGER,
    headcount INTEGER,
    ft_equivalent DECIMAL(10,2),
    -- Deductions
    holiday_hours DECIMAL(10,2),
    leave_hours DECIMAL(10,2),
    sick_leave_hours DECIMAL(10,2),
    training_hours DECIMAL(10,2),
    extra_working_hours DECIMAL(10,2),
    -- Productive hours by stream line
    productive_hours DECIMAL(10,2),
    product_hours DECIMAL(10,2),
    client_hours DECIMAL(10,2),
    support_hours DECIMAL(10,2),
    rd_hours DECIMAL(10,2),
    internal_hours DECIMAL(10,2),
    -- KPIs
    productivity_rate DECIMAL(5,2),
    occupation_rate DECIMAL(5,2),
    availability_rate DECIMAL(5,2),
    correction_rate DECIMAL(5,2),
    yield_rate DECIMAL(5,2),
    -- Valorization
    direct_cost_tnd DECIMAL(15,2),
    overhead_cost_tnd DECIMAL(15,2),
    total_cost_tnd DECIMAL(15,2),
    exchange_rate DECIMAL(10,4),
    total_cost_usd DECIMAL(15,2),
    cost_per_hour_tnd DECIMAL(10,2),
    cost_per_fte_tnd DECIMAL(15,2),
    -- Metadata
    generated_by UUID,
    generated_at TIMESTAMP,
    validated_by UUID,
    validated_at TIMESTAMP,
    validation_comment TEXT,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- CRMA Detail by employee
CREATE TABLE production.crma_detail (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    crma_id UUID NOT NULL REFERENCES production.crma(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL,
    employee_name VARCHAR(200),
    job_title VARCHAR(100),
    ft_equivalent DECIMAL(5,2),
    productive_hours DECIMAL(10,2),
    total_hours DECIMAL(10,2),
    productivity_rate DECIMAL(5,2),
    stream_line_breakdown JSONB,
    activity_type_breakdown JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- KPI Configuration
CREATE TABLE production.kpi_configuration (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    kpi_code VARCHAR(50) NOT NULL UNIQUE,
    kpi_name VARCHAR(100) NOT NULL,
    description TEXT,
    target_value DECIMAL(10,2) NOT NULL,
    warning_threshold DECIMAL(10,2),
    critical_threshold DECIMAL(10,2),
    unit VARCHAR(20),
    effective_from DATE NOT NULL,
    effective_to DATE,
    department_id UUID,
    created_by UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Hourly Rate Configuration
CREATE TABLE production.hourly_rate (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_profile VARCHAR(50) NOT NULL,
    seniority_level VARCHAR(30) NOT NULL,
    rate_tnd DECIMAL(10,2) NOT NULL,
    effective_from DATE NOT NULL,
    effective_to DATE,
    created_by UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_rate_profile_seniority_date UNIQUE (job_profile, seniority_level, effective_from)
);

-- Indexes for production schema
CREATE INDEX idx_crma_period ON production.crma(period);
CREATE INDEX idx_crma_scope ON production.crma(scope);
CREATE INDEX idx_crma_status ON production.crma(status);
CREATE INDEX idx_crma_detail_crma ON production.crma_detail(crma_id);
CREATE INDEX idx_crma_detail_employee ON production.crma_detail(employee_id);

-- ============================================================================
-- SCHEMA: analytics (Epic 8)
-- ============================================================================
CREATE SCHEMA IF NOT EXISTS analytics;

-- Skill Evaluation Trend (v6.6 Dashboard)
CREATE TABLE analytics.skill_evaluation_trend (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL,
    employee_name VARCHAR(200),
    department_id UUID,
    department_name VARCHAR(100),
    competency_id UUID NOT NULL,
    competency_name VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    evaluation_date DATE NOT NULL,
    evaluation_type VARCHAR(30),
    evaluator_id UUID,
    evaluator_name VARCHAR(200),
    level DECIMAL(3,2) NOT NULL,
    previous_level DECIMAL(3,2),
    progression DECIMAL(3,2),
    source_evaluation_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Export History
CREATE TABLE analytics.export_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    export_type VARCHAR(50) NOT NULL,
    format VARCHAR(20) NOT NULL,
    filename VARCHAR(255) NOT NULL,
    file_size_bytes BIGINT,
    parameters JSONB,
    generated_by UUID NOT NULL,
    generated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP,
    download_count INTEGER DEFAULT 0,
    last_downloaded_at TIMESTAMP
);

-- Indexes for analytics schema
CREATE INDEX idx_trend_employee ON analytics.skill_evaluation_trend(employee_id);
CREATE INDEX idx_trend_competency ON analytics.skill_evaluation_trend(competency_id);
CREATE INDEX idx_trend_date ON analytics.skill_evaluation_trend(evaluation_date);
CREATE INDEX idx_trend_category ON analytics.skill_evaluation_trend(category);
CREATE INDEX idx_trend_dept ON analytics.skill_evaluation_trend(department_id);

-- ============================================================================
-- Job Queue for async processing (replaces Kafka)
-- ============================================================================
CREATE TABLE public.async_jobs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    job_type VARCHAR(50) NOT NULL,
    payload JSONB NOT NULL,
    priority INTEGER DEFAULT 5,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    attempts INTEGER DEFAULT 0,
    max_attempts INTEGER DEFAULT 3,
    scheduled_at TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    error_message TEXT,
    result JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

CREATE INDEX idx_jobs_status_priority ON public.async_jobs(status, priority, scheduled_at);
CREATE INDEX idx_jobs_type ON public.async_jobs(job_type);

-- ============================================================================
-- Comments
-- ============================================================================
COMMENT ON SCHEMA workflow IS 'Epic 15 - Workflow & Historique Matrices';
COMMENT ON SCHEMA evaluation IS 'Epic 16 - Évaluation Matrice Individuelle';
COMMENT ON SCHEMA promotion IS 'Epic 17 - Promotion Step Ladder';
COMMENT ON SCHEMA production IS 'Epic 18 - Production Monitoring';
COMMENT ON SCHEMA analytics IS 'Epic 8 - Reporting & Analytics';

COMMENT ON TABLE workflow.workflow_instance IS 'US-WH-001: Workflow organisationnel 3 niveaux';
COMMENT ON TABLE workflow.workflow_history IS 'US-WH-004, US-WH-005: Historisation et audit trail';
COMMENT ON TABLE workflow.workflow_delegation IS 'US-WH-006: Délégation de validation';
COMMENT ON TABLE evaluation.individual_evaluation IS 'US-EMI-001: Workflow bipartite Manager/Collaborateur';
COMMENT ON TABLE promotion.step_promotion IS 'US-PSL-001 to US-PSL-005: Promotion step ladder';
COMMENT ON TABLE production.crma IS 'US-PM-001: Compte Rendu Mensuel d Activité';
COMMENT ON TABLE analytics.skill_evaluation_trend IS 'US-RA-011: Dashboard tendances (v6.6)';
