-- ============================================================================
-- EPM UNIFIED SCHEMA - PHASE 3: ENTRETIENS ET KEY PERSONS
-- Epics 3, 10, 13
-- ============================================================================

-- ============================================================================
-- EPIC 3: ENTRETIENS ET CAMPAGNES
-- ============================================================================

-- Templates d'entretiens
CREATE TABLE IF NOT EXISTS interview_template (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('annual', 'professional', 'mid_year', 'probation', 'exit')),
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    version INTEGER DEFAULT 1,
    created_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Sections des templates
CREATE TABLE IF NOT EXISTS template_section (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    template_id UUID NOT NULL REFERENCES interview_template(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    order_index INTEGER NOT NULL,
    is_mandatory BOOLEAN DEFAULT false,
    section_type VARCHAR(30) DEFAULT 'standard',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_section_template ON template_section(template_id);

-- Questions des templates
CREATE TABLE IF NOT EXISTS template_question (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    section_id UUID NOT NULL REFERENCES template_section(id) ON DELETE CASCADE,
    text TEXT NOT NULL,
    question_type VARCHAR(30) NOT NULL CHECK (question_type IN ('textarea', 'rating', 'choice', 'multi_choice', 'competency_eval', 'objective_review')),
    is_required BOOLEAN DEFAULT false,
    order_index INTEGER NOT NULL,
    options JSONB,
    scale_min INTEGER,
    scale_max INTEGER,
    help_text TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_question_section ON template_question(section_id);

-- Campagnes d'entretiens
CREATE TABLE IF NOT EXISTS interview_campaign (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    campaign_type VARCHAR(20) NOT NULL CHECK (campaign_type IN ('annual', 'professional', 'mid_year')),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    template_id UUID NOT NULL REFERENCES interview_template(id),
    status VARCHAR(20) DEFAULT 'draft' CHECK (status IN ('draft', 'active', 'closed', 'archived')),
    scope_type VARCHAR(20) DEFAULT 'company' CHECK (scope_type IN ('company', 'department', 'custom')),
    scope_departments UUID[],
    reminder_days INTEGER[] DEFAULT '{14, 7, 3}',
    created_by UUID REFERENCES employee(id),
    launched_at TIMESTAMP WITH TIME ZONE,
    closed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT valid_campaign_dates CHECK (end_date > start_date)
);

CREATE INDEX IF NOT EXISTS idx_campaign_status ON interview_campaign(status);
CREATE INDEX IF NOT EXISTS idx_campaign_dates ON interview_campaign(start_date, end_date);

-- Entretiens individuels
CREATE TABLE IF NOT EXISTS interview (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    campaign_id UUID NOT NULL REFERENCES interview_campaign(id),
    employee_id UUID NOT NULL REFERENCES employee(id),
    manager_id UUID NOT NULL REFERENCES employee(id),
    status VARCHAR(20) DEFAULT 'pending' CHECK (status IN ('pending', 'scheduled', 'self_eval', 'mgr_eval', 'interview', 'validation', 'signed', 'cancelled')),
    scheduled_date TIMESTAMP WITH TIME ZONE,
    scheduled_duration INTEGER DEFAULT 60,
    location VARCHAR(200),
    is_remote BOOLEAN DEFAULT false,
    meeting_link VARCHAR(500),
    self_score NUMERIC(3,2),
    manager_score NUMERIC(3,2),
    final_score NUMERIC(3,2),
    self_completed_at TIMESTAMP WITH TIME ZONE,
    manager_completed_at TIMESTAMP WITH TIME ZONE,
    interview_conducted_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (campaign_id, employee_id)
);

CREATE INDEX IF NOT EXISTS idx_interview_employee ON interview(employee_id);
CREATE INDEX IF NOT EXISTS idx_interview_campaign ON interview(campaign_id);
CREATE INDEX IF NOT EXISTS idx_interview_status ON interview(status);

-- Réponses aux questions d'entretien
CREATE TABLE IF NOT EXISTS interview_response (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    interview_id UUID NOT NULL REFERENCES interview(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES template_question(id),
    respondent_type VARCHAR(10) NOT NULL CHECK (respondent_type IN ('employee', 'manager')),
    response_text TEXT,
    response_rating INTEGER,
    response_choices JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (interview_id, question_id, respondent_type)
);

CREATE INDEX IF NOT EXISTS idx_response_interview ON interview_response(interview_id);

-- Signatures d'entretien
CREATE TABLE IF NOT EXISTS interview_signature (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    interview_id UUID NOT NULL REFERENCES interview(id) ON DELETE CASCADE,
    signer_id UUID NOT NULL REFERENCES employee(id),
    signer_type VARCHAR(10) NOT NULL CHECK (signer_type IN ('employee', 'manager')),
    signed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_address INET,
    user_agent TEXT,
    signature_hash VARCHAR(256),
    comments TEXT,
    UNIQUE (interview_id, signer_type)
);

-- Rappels d'entretien
CREATE TABLE IF NOT EXISTS interview_reminder (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    interview_id UUID NOT NULL REFERENCES interview(id) ON DELETE CASCADE,
    reminder_type VARCHAR(20) NOT NULL,
    channel VARCHAR(20) NOT NULL CHECK (channel IN ('email', 'notification', 'sms')),
    recipient_id UUID NOT NULL REFERENCES employee(id),
    sent_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'sent' CHECK (status IN ('pending', 'sent', 'failed', 'bounced')),
    escalated BOOLEAN DEFAULT false,
    escalated_to UUID REFERENCES employee(id)
);

CREATE INDEX IF NOT EXISTS idx_reminder_interview ON interview_reminder(interview_id);

-- ============================================================================
-- EPIC 10: KEY PERSONS (PERSONNES CLÉS)
-- ============================================================================

-- Scoring et classification Key Person
CREATE TABLE IF NOT EXISTS key_person (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id) UNIQUE,
    total_score NUMERIC(5,2) NOT NULL DEFAULT 0,
    criticality_score NUMERIC(5,2) DEFAULT 0,
    rarity_score NUMERIC(5,2) DEFAULT 0,
    impact_score NUMERIC(5,2) DEFAULT 0,
    risk_score NUMERIC(5,2) DEFAULT 0,
    classification VARCHAR(10) NOT NULL DEFAULT 'LOW' CHECK (classification IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    is_mentor_active BOOLEAN DEFAULT false,
    is_trainer_active BOOLEAN DEFAULT false,
    mentoring_hours NUMERIC(8,2) DEFAULT 0,
    training_hours NUMERIC(8,2) DEFAULT 0,
    review_hours NUMERIC(8,2) DEFAULT 0,
    last_calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_key_person_classification ON key_person(classification);
CREATE INDEX IF NOT EXISTS idx_key_person_score ON key_person(total_score DESC);

-- Détails du scoring Key Person
CREATE TABLE IF NOT EXISTS key_person_score_detail (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    key_person_id UUID NOT NULL REFERENCES key_person(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL REFERENCES competency(id),
    skill_level INTEGER,
    is_critical BOOLEAN DEFAULT false,
    is_rare BOOLEAN DEFAULT false,
    hhi_index NUMERIC(4,3),
    practice_hours NUMERIC(8,2),
    contribution_score NUMERIC(5,2),
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_score_detail_kp ON key_person_score_detail(key_person_id);
CREATE INDEX IF NOT EXISTS idx_score_detail_comp ON key_person_score_detail(competency_id);

-- Plans de succession
CREATE TABLE IF NOT EXISTS succession_plan (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    key_person_id UUID NOT NULL REFERENCES key_person(id),
    position_title VARCHAR(200) NOT NULL,
    priority VARCHAR(20) DEFAULT 'MEDIUM' CHECK (priority IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    target_date DATE,
    notes TEXT,
    created_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_succession_kp ON succession_plan(key_person_id);

-- Candidats à la succession
CREATE TABLE IF NOT EXISTS succession_candidate (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    succession_plan_id UUID NOT NULL REFERENCES succession_plan(id) ON DELETE CASCADE,
    candidate_id UUID NOT NULL REFERENCES employee(id),
    readiness VARCHAR(20) DEFAULT 'LONG_TERM' CHECK (readiness IN ('READY_NOW', 'READY_1Y', 'READY_2Y', 'LONG_TERM')),
    adequacy_score NUMERIC(5,2),
    gaps_identified JSONB,
    development_actions JSONB,
    ranking INTEGER,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(succession_plan_id, candidate_id)
);

CREATE INDEX IF NOT EXISTS idx_candidate_plan ON succession_candidate(succession_plan_id);
CREATE INDEX IF NOT EXISTS idx_candidate_employee ON succession_candidate(candidate_id);

-- Plans de rétention
CREATE TABLE IF NOT EXISTS retention_plan (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    key_person_id UUID NOT NULL REFERENCES key_person(id),
    risk_level VARCHAR(20) DEFAULT 'MEDIUM' CHECK (risk_level IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW')),
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    start_date DATE,
    review_date DATE,
    actions JSONB,
    budget DECIMAL(12,2),
    notes TEXT,
    created_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_retention_kp ON retention_plan(key_person_id);

-- Alertes Key Person
CREATE TABLE IF NOT EXISTS key_person_alert (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    key_person_id UUID NOT NULL REFERENCES key_person(id),
    alert_type VARCHAR(30) NOT NULL,
    severity VARCHAR(20) DEFAULT 'INFO' CHECK (severity IN ('CRITICAL', 'WARNING', 'INFO')),
    message TEXT NOT NULL,
    details JSONB,
    status VARCHAR(20) DEFAULT 'NEW' CHECK (status IN ('NEW', 'ACKNOWLEDGED', 'RESOLVED', 'DISMISSED')),
    resolved_at TIMESTAMP WITH TIME ZONE,
    resolved_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_kp_alert_kp ON key_person_alert(key_person_id);
CREATE INDEX IF NOT EXISTS idx_kp_alert_status ON key_person_alert(status);

-- ============================================================================
-- EPIC 13: OBJECTIFS SMART
-- ============================================================================

-- Objectifs
CREATE TABLE IF NOT EXISTS objective (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(30) NOT NULL UNIQUE,
    employee_id UUID NOT NULL REFERENCES employee(id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    objective_type VARCHAR(20) DEFAULT 'INDIVIDUAL' CHECK (objective_type IN ('COMPANY', 'DEPARTMENT', 'TEAM', 'INDIVIDUAL')),
    parent_objective_id UUID REFERENCES objective(id),
    category VARCHAR(50),
    
    -- Critères SMART
    is_specific BOOLEAN DEFAULT true,
    is_measurable BOOLEAN DEFAULT true,
    is_achievable BOOLEAN DEFAULT true,
    is_relevant BOOLEAN DEFAULT true,
    is_time_bound BOOLEAN DEFAULT true,
    
    -- Indicateurs
    target_value NUMERIC(12,2),
    current_value NUMERIC(12,2) DEFAULT 0,
    unit VARCHAR(50),
    
    -- Dates
    start_date DATE NOT NULL,
    due_date DATE NOT NULL,
    completed_date DATE,
    
    -- Pondération et statut
    weight NUMERIC(5,2) DEFAULT 1.0,
    progress_percent INTEGER DEFAULT 0 CHECK (progress_percent BETWEEN 0 AND 100),
    status VARCHAR(20) DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'DEFERRED')),
    
    -- Évaluation
    final_score NUMERIC(3,2),
    evaluation_comment TEXT,
    evaluated_by UUID REFERENCES employee(id),
    evaluated_at TIMESTAMP WITH TIME ZONE,
    
    -- Métadonnées
    is_visible_to_team BOOLEAN DEFAULT false,
    interview_id UUID REFERENCES interview(id),
    created_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT valid_objective_dates CHECK (due_date >= start_date)
);

CREATE INDEX IF NOT EXISTS idx_objective_employee ON objective(employee_id);
CREATE INDEX IF NOT EXISTS idx_objective_status ON objective(status);
CREATE INDEX IF NOT EXISTS idx_objective_dates ON objective(start_date, due_date);
CREATE INDEX IF NOT EXISTS idx_objective_parent ON objective(parent_objective_id);

-- Jalons d'objectifs
CREATE TABLE IF NOT EXISTS objective_milestone (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    objective_id UUID NOT NULL REFERENCES objective(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    completed_date DATE,
    is_completed BOOLEAN DEFAULT false,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_milestone_objective ON objective_milestone(objective_id);

-- Key Results (OKR)
CREATE TABLE IF NOT EXISTS objective_key_result (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    objective_id UUID NOT NULL REFERENCES objective(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    target_value NUMERIC(12,2) NOT NULL,
    current_value NUMERIC(12,2) DEFAULT 0,
    unit VARCHAR(50),
    progress_percent INTEGER DEFAULT 0,
    weight NUMERIC(3,2) DEFAULT 1.0,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_kr_objective ON objective_key_result(objective_id);

-- Historique des mises à jour d'objectifs
CREATE TABLE IF NOT EXISTS objective_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    objective_id UUID NOT NULL REFERENCES objective(id) ON DELETE CASCADE,
    field_changed VARCHAR(50) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    changed_by UUID REFERENCES employee(id),
    change_reason TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_obj_history_objective ON objective_history(objective_id);

-- Commentaires sur objectifs
CREATE TABLE IF NOT EXISTS objective_comment (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    objective_id UUID NOT NULL REFERENCES objective(id) ON DELETE CASCADE,
    author_id UUID NOT NULL REFERENCES employee(id),
    comment_type VARCHAR(20) DEFAULT 'comment' CHECK (comment_type IN ('comment', 'progress_update', 'blocker', 'feedback')),
    content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_obj_comment_objective ON objective_comment(objective_id);
