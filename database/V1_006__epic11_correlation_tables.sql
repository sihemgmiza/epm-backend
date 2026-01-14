-- ============================================================================
-- EPM - Excellence Performance Management
-- Migration V1_006__epic11_correlation_tables.sql
-- Epic 11: Corrélation Timesheet/Compétences - Tables complémentaires
-- ============================================================================

-- Extension de la table odoo_timesheet avec colonnes manquantes (18 colonnes)
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS project_id BIGINT;
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS project_code VARCHAR(50);
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS project_type VARCHAR(30);
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS squad_id BIGINT;
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS odoo_employee_id BIGINT;
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS activity_type VARCHAR(30);
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS task_type VARCHAR(50);
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS tag_names TEXT;
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS internal_task_category VARCHAR(50);
ALTER TABLE odoo_timesheet ADD COLUMN IF NOT EXISTS import_batch_id UUID;

-- Index supplémentaires pour performance
CREATE INDEX IF NOT EXISTS idx_timesheet_project_type ON odoo_timesheet(project_type);
CREATE INDEX IF NOT EXISTS idx_timesheet_activity_type ON odoo_timesheet(activity_type);
CREATE INDEX IF NOT EXISTS idx_timesheet_import_batch ON odoo_timesheet(import_batch_id);

-- Table: import_batch (traçabilité des imports - US-TSC-001)
CREATE TABLE IF NOT EXISTS import_batch (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    filename VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'IN_PROGRESS',
    total_rows INTEGER,
    imported_rows INTEGER DEFAULT 0,
    skipped_rows INTEGER DEFAULT 0,
    error_rows INTEGER DEFAULT 0,
    error_message TEXT,
    imported_by UUID,
    started_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_import_batch_status ON import_batch(status);
CREATE INDEX IF NOT EXISTS idx_import_batch_started ON import_batch(started_at DESC);

-- Table: activity_type_mapping (US-TSC-003)
CREATE TABLE IF NOT EXISTS activity_type_mapping (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    activity_type VARCHAR(30) NOT NULL,
    competency_id UUID NOT NULL REFERENCES competency(id),
    weight INTEGER CHECK (weight >= 0 AND weight <= 100),
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(activity_type, competency_id)
);

CREATE INDEX IF NOT EXISTS idx_activity_mapping_type ON activity_type_mapping(activity_type);
CREATE INDEX IF NOT EXISTS idx_activity_mapping_comp ON activity_type_mapping(competency_id);

-- Table: employee_skill_metric (US-TSC-005, US-TSC-011 - métriques pré-calculées)
CREATE TABLE IF NOT EXISTS employee_skill_metric (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id),
    competency_id UUID NOT NULL REFERENCES competency(id),
    period_year INTEGER NOT NULL,
    period_month INTEGER NOT NULL,
    total_hours_12m DECIMAL(10,2) DEFAULT 0,
    total_hours_6m DECIMAL(10,2) DEFAULT 0,
    total_hours_3m DECIMAL(10,2) DEFAULT 0,
    is_practiced BOOLEAN DEFAULT FALSE,
    practice_score INTEGER CHECK (practice_score >= 0 AND practice_score <= 100),
    trend VARCHAR(10) DEFAULT 'STABLE',
    last_practice_date DATE,
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    UNIQUE(employee_id, competency_id, period_year, period_month)
);

CREATE INDEX IF NOT EXISTS idx_esm_employee ON employee_skill_metric(employee_id);
CREATE INDEX IF NOT EXISTS idx_esm_competency ON employee_skill_metric(competency_id);
CREATE INDEX IF NOT EXISTS idx_esm_practiced ON employee_skill_metric(is_practiced);
CREATE INDEX IF NOT EXISTS idx_esm_period ON employee_skill_metric(period_year, period_month);

-- Table: skill_concentration_risk (US-TSC-008 - analyse HHI)
CREATE TABLE IF NOT EXISTS skill_concentration_risk (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    competency_id UUID NOT NULL REFERENCES competency(id),
    department_id UUID,
    period_year INTEGER NOT NULL,
    period_month INTEGER NOT NULL,
    hhi_index DECIMAL(8,6) NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    total_employees INTEGER DEFAULT 0,
    employees_with_skill INTEGER DEFAULT 0,
    top_holder_percent DECIMAL(5,2),
    top_holder_id UUID REFERENCES employee(id),
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    UNIQUE(competency_id, department_id, period_year, period_month)
);

CREATE INDEX IF NOT EXISTS idx_scr_competency ON skill_concentration_risk(competency_id);
CREATE INDEX IF NOT EXISTS idx_scr_department ON skill_concentration_risk(department_id);
CREATE INDEX IF NOT EXISTS idx_scr_risk_level ON skill_concentration_risk(risk_level);
CREATE INDEX IF NOT EXISTS idx_scr_period ON skill_concentration_risk(period_year, period_month);

-- Table: emerging_skill (US-TSC-007 - détection compétences émergentes)
CREATE TABLE IF NOT EXISTS emerging_skill (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tag_name VARCHAR(200) NOT NULL,
    competency_id UUID REFERENCES competency(id),
    department_id UUID,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    employee_count INTEGER DEFAULT 0,
    total_hours DECIMAL(10,2) DEFAULT 0,
    previous_hours DECIMAL(10,2) DEFAULT 0,
    growth_rate DECIMAL(8,4),
    is_mapped BOOLEAN DEFAULT FALSE,
    first_seen DATE,
    calculated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_emerging_tag ON emerging_skill(tag_name);
CREATE INDEX IF NOT EXISTS idx_emerging_growth ON emerging_skill(growth_rate DESC);
CREATE INDEX IF NOT EXISTS idx_emerging_period ON emerging_skill(period_start, period_end);

-- Table: training_recommendation (US-TSC-012)
CREATE TABLE IF NOT EXISTS training_recommendation (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_id UUID NOT NULL REFERENCES employee(id),
    competency_id UUID NOT NULL REFERENCES competency(id),
    reason VARCHAR(30) NOT NULL,
    practice_hours DECIMAL(10,2),
    current_level INTEGER,
    suggested_level INTEGER,
    suggested_trainings TEXT[],
    suggested_certifications TEXT[],
    is_viewed BOOLEAN DEFAULT FALSE,
    is_dismissed BOOLEAN DEFAULT FALSE,
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_training_rec_employee ON training_recommendation(employee_id);
CREATE INDEX IF NOT EXISTS idx_training_rec_competency ON training_recommendation(competency_id);
CREATE INDEX IF NOT EXISTS idx_training_rec_viewed ON training_recommendation(is_viewed);

-- Ajouter colonne validated à tag_competency_mapping si absente
ALTER TABLE tag_competency_mapping ADD COLUMN IF NOT EXISTS odoo_tag_name VARCHAR(200);

-- Fonction de calcul du score de pratique
CREATE OR REPLACE FUNCTION calculate_practice_score(hours DECIMAL) RETURNS INTEGER AS $$
BEGIN
    -- Score basé sur les heures: 0-100
    -- 40h = seuil pratiqué = 50 points
    -- 100h = 75 points  
    -- 200h+ = 100 points
    IF hours >= 200 THEN RETURN 100;
    ELSIF hours >= 100 THEN RETURN 75 + ((hours - 100) / 4)::INTEGER;
    ELSIF hours >= 40 THEN RETURN 50 + ((hours - 40) / 2.4)::INTEGER;
    ELSE RETURN (hours / 0.8)::INTEGER;
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Fonction de calcul HHI
CREATE OR REPLACE FUNCTION calculate_hhi(employee_hours DECIMAL[]) RETURNS DECIMAL AS $$
DECLARE
    total DECIMAL := 0;
    hhi DECIMAL := 0;
    share DECIMAL;
    h DECIMAL;
BEGIN
    -- Calculer le total
    FOREACH h IN ARRAY employee_hours LOOP
        total := total + h;
    END LOOP;
    
    IF total = 0 THEN RETURN 0; END IF;
    
    -- Calculer HHI = Σ(part_i)²
    FOREACH h IN ARRAY employee_hours LOOP
        share := h / total;
        hhi := hhi + (share * share);
    END LOOP;
    
    RETURN hhi;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Fonction pour déterminer le niveau de risque HHI
CREATE OR REPLACE FUNCTION get_hhi_risk_level(hhi DECIMAL) RETURNS VARCHAR AS $$
BEGIN
    IF hhi > 0.70 THEN RETURN 'CRITICAL';
    ELSIF hhi > 0.50 THEN RETURN 'HIGH';
    ELSIF hhi > 0.25 THEN RETURN 'MEDIUM';
    ELSE RETURN 'LOW';
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Job de recalcul des métriques (à exécuter quotidiennement après l'import)
CREATE OR REPLACE FUNCTION refresh_employee_skill_metrics() RETURNS void AS $$
DECLARE
    current_year INTEGER := EXTRACT(YEAR FROM CURRENT_DATE);
    current_month INTEGER := EXTRACT(MONTH FROM CURRENT_DATE);
BEGIN
    -- Supprimer les métriques de la période courante
    DELETE FROM employee_skill_metric 
    WHERE period_year = current_year AND period_month = current_month;
    
    -- Recalculer depuis les timesheets
    INSERT INTO employee_skill_metric (
        employee_id, competency_id, period_year, period_month,
        total_hours_12m, total_hours_6m, total_hours_3m,
        is_practiced, practice_score, trend, last_practice_date, calculated_at
    )
    SELECT 
        ot.employee_id,
        tcm.competency_id,
        current_year,
        current_month,
        COALESCE(SUM(CASE WHEN ot.date >= CURRENT_DATE - INTERVAL '12 months' THEN ot.hours ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN ot.date >= CURRENT_DATE - INTERVAL '6 months' THEN ot.hours ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN ot.date >= CURRENT_DATE - INTERVAL '3 months' THEN ot.hours ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN ot.date >= CURRENT_DATE - INTERVAL '12 months' THEN ot.hours ELSE 0 END), 0) >= 40,
        calculate_practice_score(COALESCE(SUM(CASE WHEN ot.date >= CURRENT_DATE - INTERVAL '12 months' THEN ot.hours ELSE 0 END), 0)),
        'STABLE',
        MAX(ot.date),
        CURRENT_TIMESTAMP
    FROM odoo_timesheet ot
    JOIN tag_competency_mapping tcm ON tcm.odoo_tag_name = ANY(string_to_array(ot.tag_names, ','))
    WHERE tcm.is_active = TRUE
    GROUP BY ot.employee_id, tcm.competency_id;
    
    RAISE NOTICE 'Employee skill metrics refreshed for %/%', current_year, current_month;
END;
$$ LANGUAGE plpgsql;

-- Données initiales pour activity_type_mapping
INSERT INTO activity_type_mapping (activity_type, competency_id, weight, description) 
SELECT 'EXECUTION', c.id, 40, 'Développement et implémentation'
FROM competency c WHERE c.code = 'DEV' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO activity_type_mapping (activity_type, competency_id, weight, description)
SELECT 'ANALYSIS', c.id, 25, 'Analyse et conception'
FROM competency c WHERE c.code = 'ANALYSIS' LIMIT 1
ON CONFLICT DO NOTHING;

INSERT INTO activity_type_mapping (activity_type, competency_id, weight, description)
SELECT 'REVIEW', c.id, 20, 'Revue de code et qualité'
FROM competency c WHERE c.code = 'QUALITY' LIMIT 1
ON CONFLICT DO NOTHING;

-- Ajout patterns internes pour détection mentors/trainers (RG-TS-11)
INSERT INTO internal_activity_mapping (pattern, activity_type, is_active) VALUES
('Onboarding', 'MENTORING', TRUE),
('Suivi stagiaire', 'MENTORING', TRUE),
('Coaching', 'MENTORING', TRUE),
('Parrainage', 'MENTORING', TRUE),
('Mentorat', 'MENTORING', TRUE),
('Formation', 'TRAINER', TRUE),
('Training', 'TRAINER', TRUE),
('Workshop', 'TRAINER', TRUE),
('Atelier', 'TRAINER', TRUE),
('Code review', 'REVIEW', TRUE),
('Technical review', 'REVIEW', TRUE)
ON CONFLICT DO NOTHING;

-- Commentaires sur les tables
COMMENT ON TABLE import_batch IS 'Epic 11 US-TSC-001: Traçabilité des imports Odoo';
COMMENT ON TABLE employee_skill_metric IS 'Epic 11 US-TSC-005/011: Métriques de pratique par employé/compétence';
COMMENT ON TABLE skill_concentration_risk IS 'Epic 11 US-TSC-008: Analyse de concentration HHI';
COMMENT ON TABLE emerging_skill IS 'Epic 11 US-TSC-007: Compétences émergentes détectées';
COMMENT ON TABLE training_recommendation IS 'Epic 11 US-TSC-012: Recommandations formation basées sur pratique';
COMMENT ON FUNCTION calculate_practice_score IS 'Calcule le score de pratique (0-100) basé sur les heures';
COMMENT ON FUNCTION calculate_hhi IS 'Calcule l''indice Herfindahl-Hirschman de concentration';
