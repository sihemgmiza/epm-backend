-- ============================================================================
-- EPM UNIFIED SCHEMA - PHASE 2: PROFILS ET CARRIÈRES
-- Epics 2, 4, 12
-- ============================================================================

-- ============================================================================
-- EPIC 2: PROFIL DE COMPÉTENCES
-- ============================================================================

-- Compétences des employés (profil individuel)
CREATE TABLE IF NOT EXISTS employee_skill (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL REFERENCES competency(id),
    current_level INT CHECK (current_level BETWEEN 1 AND 5),
    validated_level INT CHECK (validated_level BETWEEN 1 AND 5),
    target_level INT CHECK (target_level BETWEEN 1 AND 5),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    acquired_date DATE,
    last_used_date DATE,
    practice_score DECIMAL(3,2),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(employee_id, competency_id)
);

CREATE INDEX IF NOT EXISTS idx_employee_skill_employee ON employee_skill(employee_id);
CREATE INDEX IF NOT EXISTS idx_employee_skill_competency ON employee_skill(competency_id);
CREATE INDEX IF NOT EXISTS idx_employee_skill_status ON employee_skill(status);

-- Évaluations de compétences
CREATE TABLE IF NOT EXISTS skill_evaluation (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_skill_id UUID NOT NULL REFERENCES employee_skill(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL REFERENCES employee(id),
    competency_id UUID NOT NULL REFERENCES competency(id),
    evaluation_type VARCHAR(20) NOT NULL,
    previous_level INT,
    evaluated_level INT NOT NULL CHECK (evaluated_level BETWEEN 1 AND 5),
    comment TEXT,
    evidence TEXT,
    evidence_urls JSONB,
    evaluator_id UUID REFERENCES employee(id),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    validated_by UUID REFERENCES employee(id),
    validated_at TIMESTAMP WITH TIME ZONE,
    rejection_reason TEXT,
    evaluation_context VARCHAR(50),
    campaign_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_skill_eval_employee ON skill_evaluation(employee_id);
CREATE INDEX IF NOT EXISTS idx_skill_eval_skill ON skill_evaluation(employee_skill_id);
CREATE INDEX IF NOT EXISTS idx_skill_eval_status ON skill_evaluation(status);

-- Alertes d'écart
CREATE TABLE IF NOT EXISTS evaluation_gap_alert (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id),
    competency_id UUID NOT NULL REFERENCES competency(id),
    self_evaluation_id UUID REFERENCES skill_evaluation(id),
    manager_evaluation_id UUID REFERENCES skill_evaluation(id),
    self_level INT NOT NULL,
    manager_level INT NOT NULL,
    gap_value INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    assigned_to UUID REFERENCES employee(id),
    resolution_comment TEXT,
    resolved_at TIMESTAMP WITH TIME ZONE,
    resolved_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_gap_alert_employee ON evaluation_gap_alert(employee_id);
CREATE INDEX IF NOT EXISTS idx_gap_alert_status ON evaluation_gap_alert(status);

-- Badges des employés
CREATE TABLE IF NOT EXISTS employee_badge (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
    badge_code VARCHAR(50) NOT NULL,
    badge_name VARCHAR(100) NOT NULL,
    badge_description TEXT,
    badge_icon VARCHAR(100),
    badge_level VARCHAR(20),
    awarded_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    awarded_by VARCHAR(50),
    award_reason TEXT,
    expires_at TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN DEFAULT TRUE,
    UNIQUE(employee_id, badge_code)
);

CREATE INDEX IF NOT EXISTS idx_badge_employee ON employee_badge(employee_id);

-- Certifications des employés
CREATE TABLE IF NOT EXISTS employee_certification (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
    certification_name VARCHAR(200) NOT NULL,
    issuing_organization VARCHAR(200) NOT NULL,
    credential_id VARCHAR(100),
    credential_url VARCHAR(500),
    issue_date DATE NOT NULL,
    expiry_date DATE,
    document_path VARCHAR(500),
    linked_competencies JSONB,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    verified_by UUID REFERENCES employee(id),
    verified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_cert_employee ON employee_certification(employee_id);
CREATE INDEX IF NOT EXISTS idx_cert_expiry ON employee_certification(expiry_date);

-- Score pratique mensuel
CREATE TABLE IF NOT EXISTS employee_practice_score (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id),
    competency_id UUID NOT NULL REFERENCES competency(id),
    period_year INTEGER NOT NULL,
    period_month INTEGER NOT NULL,
    total_hours DECIMAL(6,2) DEFAULT 0,
    weighted_hours DECIMAL(6,2) DEFAULT 0,
    practice_score DECIMAL(3,2) DEFAULT 0,
    project_count INT DEFAULT 0,
    project_diversity_score DECIMAL(3,2),
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(employee_id, competency_id, period_year, period_month)
);

CREATE INDEX IF NOT EXISTS idx_practice_employee ON employee_practice_score(employee_id);
CREATE INDEX IF NOT EXISTS idx_practice_competency ON employee_practice_score(competency_id);

-- ============================================================================
-- EPIC 4: SOUHAITS ET ASPIRATIONS
-- ============================================================================

DO $$ BEGIN
    CREATE TYPE wish_type AS ENUM (
        'MOBILITY_GEO', 'MOBILITY_FUNC', 'EVOLUTION', 
        'FORMATION', 'PROJECT', 'MANAGEMENT', 'EXPERTISE', 'OTHER'
    );
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

CREATE TABLE IF NOT EXISTS employee_wish (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id) ON DELETE CASCADE,
    wish_type VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    target_department_id UUID REFERENCES department(id),
    target_job_profile_id UUID,
    target_location VARCHAR(100),
    target_ladder_step_id UUID,
    timeframe VARCHAR(20),
    desired_date DATE,
    priority INT DEFAULT 3 CHECK (priority BETWEEN 1 AND 5),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    is_confidential BOOLEAN DEFAULT FALSE,
    expressed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    achieved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_wish_employee ON employee_wish(employee_id);
CREATE INDEX IF NOT EXISTS idx_wish_type ON employee_wish(wish_type);
CREATE INDEX IF NOT EXISTS idx_wish_status ON employee_wish(status);

-- ============================================================================
-- EPIC 12: CAREER LADDERS
-- ============================================================================

-- Filières de carrière
CREATE TABLE IF NOT EXISTS career_filiere (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    department_id UUID REFERENCES department(id),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Career Ladders
CREATE TABLE IF NOT EXISTS career_ladder (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    filiere_id UUID NOT NULL REFERENCES career_filiere(id),
    ladder_type VARCHAR(20) DEFAULT 'EXPERT',
    status VARCHAR(20) DEFAULT 'ACTIVE',
    version INTEGER DEFAULT 1,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ladder_filiere ON career_ladder(filiere_id);

-- Étapes du Career Ladder
CREATE TABLE IF NOT EXISTS career_ladder_step (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    ladder_id UUID NOT NULL REFERENCES career_ladder(id) ON DELETE CASCADE,
    code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    step_order INTEGER NOT NULL,
    level_range_min INTEGER,
    level_range_max INTEGER,
    salary_band VARCHAR(50),
    responsibilities TEXT[],
    typical_experience_years INTEGER,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(ladder_id, step_order)
);

CREATE INDEX IF NOT EXISTS idx_step_ladder ON career_ladder_step(ladder_id);

-- Compétences requises par étape
CREATE TABLE IF NOT EXISTS ladder_step_competency (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    step_id UUID NOT NULL REFERENCES career_ladder_step(id) ON DELETE CASCADE,
    competency_id UUID NOT NULL REFERENCES competency(id),
    required_level INTEGER CHECK (required_level BETWEEN 1 AND 5),
    is_mandatory BOOLEAN DEFAULT FALSE,
    weight DECIMAL(3,2) DEFAULT 1.0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(step_id, competency_id)
);

CREATE INDEX IF NOT EXISTS idx_step_competency_step ON ladder_step_competency(step_id);
CREATE INDEX IF NOT EXISTS idx_step_competency_comp ON ladder_step_competency(competency_id);

-- Position actuelle de l'employé dans le Career Ladder
CREATE TABLE IF NOT EXISTS employee_career_position (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id),
    ladder_id UUID NOT NULL REFERENCES career_ladder(id),
    current_step_id UUID NOT NULL REFERENCES career_ladder_step(id),
    effective_from DATE NOT NULL DEFAULT CURRENT_DATE,
    effective_to DATE,
    score_actual DECIMAL(5,2),
    score_target DECIMAL(5,2),
    score_profile DECIMAL(5,2),
    validated_by UUID REFERENCES employee(id),
    validated_at TIMESTAMP WITH TIME ZONE,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_career_pos_employee ON employee_career_position(employee_id);
CREATE INDEX IF NOT EXISTS idx_career_pos_ladder ON employee_career_position(ladder_id);
CREATE INDEX IF NOT EXISTS idx_career_pos_current ON employee_career_position(employee_id) WHERE effective_to IS NULL;

-- Historique des progressions
CREATE TABLE IF NOT EXISTS career_progression_history (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id),
    ladder_id UUID NOT NULL REFERENCES career_ladder(id),
    from_step_id UUID REFERENCES career_ladder_step(id),
    to_step_id UUID NOT NULL REFERENCES career_ladder_step(id),
    progression_type VARCHAR(20) NOT NULL,
    effective_date DATE NOT NULL,
    reason TEXT,
    validated_by UUID REFERENCES employee(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_progression_employee ON career_progression_history(employee_id);

-- Règles d'attribution automatique de badges
CREATE TABLE IF NOT EXISTS badge_auto_rule (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    badge_code VARCHAR(50) NOT NULL UNIQUE,
    badge_name VARCHAR(100) NOT NULL,
    badge_description TEXT,
    badge_icon VARCHAR(100),
    rule_type VARCHAR(30) NOT NULL,
    rule_config JSONB NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
