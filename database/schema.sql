-- ============================================================================
-- EPM Backend Phases 5, 6, 7 - Database Schema
-- Version: 8.1.0
-- ============================================================================

-- Create schemas
CREATE SCHEMA IF NOT EXISTS workflow;
CREATE SCHEMA IF NOT EXISTS evaluation;
CREATE SCHEMA IF NOT EXISTS promotion;
CREATE SCHEMA IF NOT EXISTS production;
CREATE SCHEMA IF NOT EXISTS analytics;

-- ============================================================================
-- PHASE 5: WORKFLOW SCHEMA (Epic 15)
-- ============================================================================

-- Workflow Configuration
CREATE TABLE IF NOT EXISTS workflow.workflow_configuration (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    is_active BOOLEAN DEFAULT TRUE,
    effective_from TIMESTAMP,
    effective_to TIMESTAMP,
    created_by UUID,
    approved_by UUID,
    approved_at TIMESTAMP,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT uk_config_matrix_version UNIQUE (matrix_type, config_version)
);

-- Workflow Instance
CREATE TABLE IF NOT EXISTS workflow.workflow_instance (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_workflow_status ON workflow.workflow_instance(status);
CREATE INDEX idx_workflow_entity ON workflow.workflow_instance(entity_type, entity_id);
CREATE INDEX idx_workflow_initiator ON workflow.workflow_instance(initiated_by);
CREATE INDEX idx_workflow_current_validator ON workflow.workflow_instance(current_validator_id);

-- Workflow Step
CREATE TABLE IF NOT EXISTS workflow.workflow_step (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_step_workflow ON workflow.workflow_step(workflow_instance_id);

-- Workflow History (Audit Trail)
CREATE TABLE IF NOT EXISTS workflow.workflow_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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

CREATE INDEX idx_history_workflow ON workflow.workflow_history(workflow_instance_id);
CREATE INDEX idx_history_actor ON workflow.workflow_history(actor_id);
CREATE INDEX idx_history_date ON workflow.workflow_history(action_date);
CREATE INDEX idx_history_session ON workflow.workflow_history(session_id);

-- Workflow Delegation
CREATE TABLE IF NOT EXISTS workflow.workflow_delegation (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_delegation_delegator ON workflow.workflow_delegation(delegator_id);
CREATE INDEX idx_delegation_delegate ON workflow.workflow_delegation(delegate_id);
CREATE INDEX idx_delegation_period ON workflow.workflow_delegation(start_date, end_date);
CREATE INDEX idx_delegation_active ON workflow.workflow_delegation(is_active);

-- ============================================================================
-- PHASE 5: EVALUATION SCHEMA (Epic 16)
-- ============================================================================

-- Individual Evaluation
CREATE TABLE IF NOT EXISTS evaluation.individual_evaluation (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    evaluation_code VARCHAR(50) NOT NULL UNIQUE,
    employee_id UUID NOT NULL,
    employee_name VARCHAR(200),
    manager_id UUID NOT NULL,
    manager_name VARCHAR(200),
    department_id UUID,
    ladder_id UUID,
    ladder_step_id UUID,
    ladder_step_name VARCHAR(100),
    status VARCHAR(30) NOT NULL,
    initiated_at TIMESTAMP NOT NULL,
    self_eval_deadline TIMESTAMP,
    self_eval_submitted_at TIMESTAMP,
    mgr_eval_deadline TIMESTAMP,
    mgr_eval_submitted_at TIMESTAMP,
    validated_at TIMESTAMP,
    has_significant_gap BOOLEAN DEFAULT FALSE,
    max_gap INTEGER,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_eval_employee ON evaluation.individual_evaluation(employee_id);
CREATE INDEX idx_eval_manager ON evaluation.individual_evaluation(manager_id);
CREATE INDEX idx_eval_status ON evaluation.individual_evaluation(status);
CREATE INDEX idx_eval_ladder_step ON evaluation.individual_evaluation(ladder_step_id);

-- Evaluation Detail
CREATE TABLE IF NOT EXISTS evaluation.evaluation_detail (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    evaluation_id UUID NOT NULL REFERENCES evaluation.individual_evaluation(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL,
    competency_name VARCHAR(200) NOT NULL,
    competency_category VARCHAR(50),
    is_mandatory BOOLEAN DEFAULT TRUE,
    expected_level INTEGER,
    self_eval_level INTEGER,
    self_eval_comment TEXT,
    self_eval_at TIMESTAMP,
    manager_eval_level INTEGER,
    manager_eval_comment TEXT,
    manager_eval_at TIMESTAMP,
    final_level INTEGER,
    final_comment TEXT,
    gap INTEGER,
    gap_vs_expected INTEGER,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_detail_eval ON evaluation.evaluation_detail(evaluation_id);
CREATE INDEX idx_detail_competency ON evaluation.evaluation_detail(competency_id);

-- Evaluation Alert
CREATE TABLE IF NOT EXISTS evaluation.evaluation_alert (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    evaluation_id UUID NOT NULL REFERENCES evaluation.individual_evaluation(id),
    employee_id UUID NOT NULL,
    competency_id UUID NOT NULL,
    competency_name VARCHAR(200),
    self_eval_level INTEGER,
    manager_eval_level INTEGER,
    gap INTEGER NOT NULL,
    alert_status VARCHAR(20) NOT NULL DEFAULT 'NEW',
    assigned_to UUID,
    resolved_at TIMESTAMP,
    resolved_by UUID,
    resolution_comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- PHASE 5: PROMOTION SCHEMA (Epic 17)
-- ============================================================================

-- Step Promotion
CREATE TABLE IF NOT EXISTS promotion.step_promotion (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    ladder_id UUID NOT NULL,
    source_step_id UUID NOT NULL,
    target_step_id UUID NOT NULL,
    evaluation_id UUID,
    proposed_by UUID NOT NULL,
    proposed_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    gap_count INTEGER NOT NULL,
    adequacy_score DECIMAL(5,2) NOT NULL,
    gap_details JSONB,
    block_reason TEXT,
    validated_by UUID,
    validated_at TIMESTAMP,
    completed_at TIMESTAMP,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE INDEX idx_promotion_employee ON promotion.step_promotion(employee_id);
CREATE INDEX idx_promotion_status ON promotion.step_promotion(status);

-- Promotion Objective
CREATE TABLE IF NOT EXISTS promotion.promotion_objective (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    promotion_id UUID NOT NULL REFERENCES promotion.step_promotion(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL,
    current_level INTEGER NOT NULL,
    target_level INTEGER NOT NULL,
    gap INTEGER NOT NULL,
    objective_title VARCHAR(300) NOT NULL,
    target_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    achieved_at TIMESTAMP,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_promo_obj_promotion ON promotion.promotion_objective(promotion_id);

-- ============================================================================
-- PHASE 6: PRODUCTION SCHEMA (Epic 18)
-- ============================================================================

-- CRMA (Compte Rendu Mensuel d'Activité)
CREATE TABLE IF NOT EXISTS production.crma (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    crma_code VARCHAR(50) NOT NULL UNIQUE,
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    scope VARCHAR(20) NOT NULL,
    scope_id UUID,
    scope_name VARCHAR(200),
    department_id UUID,
    department_name VARCHAR(100),
    working_days INTEGER NOT NULL,
    headcount INTEGER NOT NULL,
    headcount_etp DECIMAL(10,2),
    gross_capacity_hours DECIMAL(12,2),
    gross_capacity_days DECIMAL(10,2),
    absence_hours DECIMAL(10,2),
    holiday_hours DECIMAL(10,2),
    extra_working_hours DECIMAL(10,2),
    net_capacity_hours DECIMAL(12,2),
    hours_product DECIMAL(10,2),
    hours_client DECIMAL(10,2),
    hours_support DECIMAL(10,2),
    hours_rd DECIMAL(10,2),
    hours_internal DECIMAL(10,2),
    productive_hours DECIMAL(12,2),
    total_logged_hours DECIMAL(12,2),
    productivity_rate DECIMAL(5,2),
    occupation_rate DECIMAL(5,2),
    availability_rate DECIMAL(5,2),
    cost_direct_tnd DECIMAL(15,2),
    cost_total_usd DECIMAL(15,2),
    status VARCHAR(20) NOT NULL,
    generated_at TIMESTAMP,
    generated_by UUID,
    validated_at TIMESTAMP,
    validated_by UUID,
    absence_breakdown JSONB,
    stream_breakdown JSONB,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    CONSTRAINT uk_crma_period_scope UNIQUE (year, month, scope, scope_id)
);

CREATE INDEX idx_crma_period ON production.crma(year, month);
CREATE INDEX idx_crma_department ON production.crma(department_id);
CREATE INDEX idx_crma_status ON production.crma(status);

-- CRMA Detail
CREATE TABLE IF NOT EXISTS production.crma_detail (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    crma_id UUID NOT NULL REFERENCES production.crma(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL,
    employee_name VARCHAR(200),
    job_title VARCHAR(100),
    department_id UUID,
    squad_id UUID,
    etp_ratio DECIMAL(5,2),
    gross_capacity DECIMAL(10,2),
    absence_hours DECIMAL(10,2),
    net_capacity DECIMAL(10,2),
    hours_product DECIMAL(10,2),
    hours_client DECIMAL(10,2),
    hours_support DECIMAL(10,2),
    hours_rd DECIMAL(10,2),
    hours_internal DECIMAL(10,2),
    productive_hours DECIMAL(10,2),
    total_logged DECIMAL(10,2),
    extra_working_hours DECIMAL(10,2),
    productivity_rate DECIMAL(5,2),
    occupation_rate DECIMAL(5,2),
    hourly_rate_tnd DECIMAL(10,2),
    cost_tnd DECIMAL(12,2),
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_crma_detail_crma ON production.crma_detail(crma_id);
CREATE INDEX idx_crma_detail_employee ON production.crma_detail(employee_id);

-- Production KPI History
CREATE TABLE IF NOT EXISTS production.kpi_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    scope VARCHAR(20) NOT NULL,
    scope_id UUID,
    kpi_type VARCHAR(50) NOT NULL,
    kpi_value DECIMAL(12,4) NOT NULL,
    target_value DECIMAL(12,4),
    variance DECIMAL(12,4),
    status VARCHAR(20),
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_kpi_history_period ON production.kpi_history(year, month);
CREATE INDEX idx_kpi_history_type ON production.kpi_history(kpi_type);

-- Production Alert
CREATE TABLE IF NOT EXISTS production.production_alert (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    alert_type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    context JSONB,
    scope VARCHAR(20),
    scope_id UUID,
    is_acknowledged BOOLEAN DEFAULT FALSE,
    acknowledged_by UUID,
    acknowledged_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- PHASE 7: ANALYTICS SCHEMA (Epic 8)
-- ============================================================================

-- Skill Evaluation Trend (denormalized for performance)
CREATE TABLE IF NOT EXISTS analytics.skill_evaluation_trend (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    competency_id UUID NOT NULL,
    competency_name VARCHAR(200),
    competency_category VARCHAR(50),
    evaluation_date DATE NOT NULL,
    evaluation_type VARCHAR(20) NOT NULL,
    evaluation_id UUID,
    level INTEGER NOT NULL,
    previous_level INTEGER,
    change_delta INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trend_employee ON analytics.skill_evaluation_trend(employee_id);
CREATE INDEX idx_trend_competency ON analytics.skill_evaluation_trend(competency_id);
CREATE INDEX idx_trend_date ON analytics.skill_evaluation_trend(evaluation_date);

-- Report Job
CREATE TABLE IF NOT EXISTS analytics.report_job (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_type VARCHAR(50) NOT NULL,
    report_name VARCHAR(200),
    parameters JSONB,
    format VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    file_path VARCHAR(500),
    file_size_bytes BIGINT,
    error_message TEXT,
    requested_by UUID NOT NULL,
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    expires_at TIMESTAMP
);

CREATE INDEX idx_report_job_status ON analytics.report_job(status);
CREATE INDEX idx_report_job_requested_by ON analytics.report_job(requested_by);

-- Dashboard Cache
CREATE TABLE IF NOT EXISTS analytics.dashboard_cache (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cache_key VARCHAR(200) NOT NULL UNIQUE,
    cache_type VARCHAR(50) NOT NULL,
    scope_id UUID,
    data JSONB NOT NULL,
    generated_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_dashboard_cache_key ON analytics.dashboard_cache(cache_key);
CREATE INDEX idx_dashboard_cache_expires ON analytics.dashboard_cache(expires_at);

-- ============================================================================
-- GRANT PERMISSIONS
-- ============================================================================

GRANT USAGE ON SCHEMA workflow TO postgres2;
GRANT USAGE ON SCHEMA evaluation TO postgres2;
GRANT USAGE ON SCHEMA promotion TO postgres2;
GRANT USAGE ON SCHEMA production TO postgres2;
GRANT USAGE ON SCHEMA analytics TO postgres2;

GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA workflow TO postgres2;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA evaluation TO postgres2;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA promotion TO postgres2;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA production TO postgres2;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA analytics TO postgres2;

GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA workflow TO postgres2;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA evaluation TO postgres2;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA promotion TO postgres2;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA production TO postgres2;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA analytics TO postgres2;
