-- ============================================================================
-- EPM UNIFIED SCHEMA - FUNCTIONS, TRIGGERS AND INITIAL DATA
-- Version: 8.1.0
-- ============================================================================

-- ============================================================================
-- FONCTIONS UTILITAIRES
-- ============================================================================

-- Fonction de mise à jour du timestamp
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Fonction d'audit automatique
CREATE OR REPLACE FUNCTION audit_trigger_func()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_log(table_name, record_id, action, new_values, changed_by)
        VALUES (TG_TABLE_NAME, NEW.id, 'INSERT', to_jsonb(NEW), 
                current_setting('app.current_user_id', true)::uuid);
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO audit_log(table_name, record_id, action, old_values, new_values, changed_by)
        VALUES (TG_TABLE_NAME, NEW.id, 'UPDATE', to_jsonb(OLD), to_jsonb(NEW),
                current_setting('app.current_user_id', true)::uuid);
        RETURN NEW;
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO audit_log(table_name, record_id, action, old_values, changed_by)
        VALUES (TG_TABLE_NAME, OLD.id, 'DELETE', to_jsonb(OLD),
                current_setting('app.current_user_id', true)::uuid);
        RETURN OLD;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Fonction de notification pour invalidation cache
CREATE OR REPLACE FUNCTION notify_cache_invalidation()
RETURNS TRIGGER AS $$
BEGIN
    PERFORM pg_notify('cache_invalidation', json_build_object(
        'table', TG_TABLE_NAME,
        'action', TG_OP,
        'id', COALESCE(NEW.id, OLD.id)::text
    )::text);
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

-- Fonction de notification générale
CREATE OR REPLACE FUNCTION notify_event()
RETURNS TRIGGER AS $$
BEGIN
    PERFORM pg_notify('epm_events', json_build_object(
        'table', TG_TABLE_NAME,
        'action', TG_OP,
        'id', NEW.id,
        'timestamp', CURRENT_TIMESTAMP
    )::text);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Classification automatique Key Person
CREATE OR REPLACE FUNCTION classify_key_person(score NUMERIC)
RETURNS VARCHAR(10) AS $$
BEGIN
    IF score > 75 THEN RETURN 'CRITICAL';
    ELSIF score > 50 THEN RETURN 'HIGH';
    ELSIF score > 25 THEN RETURN 'MEDIUM';
    ELSE RETURN 'LOW';
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- Calcul HHI pour une compétence
CREATE OR REPLACE FUNCTION calculate_competency_hhi(p_competency_id UUID, p_department_id UUID DEFAULT NULL)
RETURNS NUMERIC AS $$
DECLARE
    v_hhi NUMERIC := 0;
    v_total_hours NUMERIC;
    v_share NUMERIC;
    rec RECORD;
BEGIN
    -- Total des heures pratiquées sur cette compétence
    SELECT COALESCE(SUM(ot.hours), 0) INTO v_total_hours
    FROM odoo_timesheet ot
    JOIN tag_competency_mapping tcm ON tcm.odoo_tag_id = ot.tag_id
    WHERE tcm.competency_id = p_competency_id
    AND ot.date >= CURRENT_DATE - INTERVAL '12 months'
    AND (p_department_id IS NULL OR EXISTS (
        SELECT 1 FROM employee e WHERE e.id = ot.employee_id AND e.department_id = p_department_id
    ));
    
    IF v_total_hours = 0 THEN
        RETURN 1.0; -- Concentration maximale si aucune pratique
    END IF;
    
    -- Calculer HHI = Σ(Si²)
    FOR rec IN 
        SELECT ot.employee_id, SUM(ot.hours) as emp_hours
        FROM odoo_timesheet ot
        JOIN tag_competency_mapping tcm ON tcm.odoo_tag_id = ot.tag_id
        WHERE tcm.competency_id = p_competency_id
        AND ot.date >= CURRENT_DATE - INTERVAL '12 months'
        AND (p_department_id IS NULL OR EXISTS (
            SELECT 1 FROM employee e WHERE e.id = ot.employee_id AND e.department_id = p_department_id
        ))
        GROUP BY ot.employee_id
    LOOP
        v_share := rec.emp_hours / v_total_hours;
        v_hhi := v_hhi + (v_share * v_share);
    END LOOP;
    
    RETURN ROUND(v_hhi, 4);
END;
$$ LANGUAGE plpgsql;

-- Calcul du Triple Score
CREATE OR REPLACE FUNCTION calculate_triple_score(
    p_employee_id UUID,
    p_step_id UUID
) RETURNS TABLE (
    score_actual DECIMAL(5,2),
    score_target DECIMAL(5,2),
    score_profile DECIMAL(5,2),
    competencies_met INT,
    competencies_total INT
) AS $$
DECLARE
    v_total INT := 0;
    v_met INT := 0;
    v_score_sum DECIMAL := 0;
    v_weight_sum DECIMAL := 0;
    rec RECORD;
BEGIN
    FOR rec IN
        SELECT 
            lsc.competency_id,
            lsc.required_level,
            lsc.weight,
            COALESCE(es.validated_level, 0) AS actual_level
        FROM ladder_step_competency lsc
        LEFT JOIN employee_skill es ON lsc.competency_id = es.competency_id 
            AND es.employee_id = p_employee_id
        WHERE lsc.step_id = p_step_id
            AND lsc.required_level IS NOT NULL
    LOOP
        v_total := v_total + 1;
        v_weight_sum := v_weight_sum + rec.weight;
        
        IF rec.actual_level >= rec.required_level THEN
            v_met := v_met + 1;
            v_score_sum := v_score_sum + rec.weight;
        ELSE
            v_score_sum := v_score_sum + (rec.weight * rec.actual_level / rec.required_level);
        END IF;
    END LOOP;
    
    IF v_weight_sum > 0 THEN
        score_actual := ROUND((v_score_sum / v_weight_sum) * 100, 2);
    ELSE
        score_actual := 0;
    END IF;
    
    score_target := score_actual;
    score_profile := ROUND((v_met::DECIMAL / NULLIF(v_total, 0)) * 100, 2);
    competencies_met := v_met;
    competencies_total := v_total;
    
    RETURN NEXT;
END;
$$ LANGUAGE plpgsql;

-- Calcul du score d'adéquation candidat/poste
CREATE OR REPLACE FUNCTION calculate_adequacy_score(
    p_employee_id UUID,
    p_job_posting_id UUID
) RETURNS TABLE (
    adequacy_score DECIMAL(5,2),
    meets_mandatory BOOLEAN,
    details JSONB
) AS $$
DECLARE
    v_total_weight DECIMAL := 0;
    v_weighted_score DECIMAL := 0;
    v_mandatory_met BOOLEAN := TRUE;
    v_details JSONB;
BEGIN
    WITH skill_comparison AS (
        SELECT 
            jps.competency_id,
            jps.required_level,
            jps.is_mandatory,
            jps.weight,
            COALESCE(es.validated_level, 0) AS employee_level,
            LEAST(COALESCE(es.validated_level, 0)::DECIMAL / jps.required_level, 1.0) AS skill_ratio
        FROM job_posting_skill jps
        LEFT JOIN employee_skill es ON es.competency_id = jps.competency_id 
            AND es.employee_id = p_employee_id
        WHERE jps.job_posting_id = p_job_posting_id
    )
    SELECT 
        SUM(weight),
        SUM(skill_ratio * weight),
        BOOL_AND(CASE WHEN is_mandatory THEN employee_level >= required_level ELSE TRUE END),
        jsonb_agg(jsonb_build_object(
            'competency_id', competency_id,
            'required_level', required_level,
            'employee_level', employee_level,
            'is_mandatory', is_mandatory,
            'met', employee_level >= required_level
        ))
    INTO v_total_weight, v_weighted_score, v_mandatory_met, v_details
    FROM skill_comparison;
    
    IF NOT v_mandatory_met THEN
        RETURN QUERY SELECT 0::DECIMAL(5,2), FALSE, v_details;
    ELSE
        RETURN QUERY SELECT 
            ROUND((v_weighted_score / NULLIF(v_total_weight, 0)) * 100, 2)::DECIMAL(5,2),
            TRUE,
            v_details;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Position 9-box
CREATE OR REPLACE FUNCTION calculate_nine_box_position(
    p_performance_score DECIMAL,
    p_potential_score DECIMAL,
    p_scale INT DEFAULT 5
) RETURNS nine_box_position AS $$
DECLARE
    v_perf_level INT;
    v_pot_level INT;
BEGIN
    v_perf_level := CASE 
        WHEN p_performance_score <= p_scale * 0.33 THEN 1
        WHEN p_performance_score <= p_scale * 0.66 THEN 2
        ELSE 3
    END;
    
    v_pot_level := CASE 
        WHEN p_potential_score <= p_scale * 0.33 THEN 1
        WHEN p_potential_score <= p_scale * 0.66 THEN 2
        ELSE 3
    END;
    
    RETURN CASE 
        WHEN v_pot_level = 3 AND v_perf_level = 1 THEN 'TOP_LEFT'
        WHEN v_pot_level = 3 AND v_perf_level = 2 THEN 'TOP_CENTER'
        WHEN v_pot_level = 3 AND v_perf_level = 3 THEN 'TOP_RIGHT'
        WHEN v_pot_level = 2 AND v_perf_level = 1 THEN 'MIDDLE_LEFT'
        WHEN v_pot_level = 2 AND v_perf_level = 2 THEN 'MIDDLE_CENTER'
        WHEN v_pot_level = 2 AND v_perf_level = 3 THEN 'MIDDLE_RIGHT'
        WHEN v_pot_level = 1 AND v_perf_level = 1 THEN 'BOTTOM_LEFT'
        WHEN v_pot_level = 1 AND v_perf_level = 2 THEN 'BOTTOM_CENTER'
        ELSE 'BOTTOM_RIGHT'
    END::nine_box_position;
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- APPLICATION DES TRIGGERS
-- ============================================================================

-- Triggers updated_at automatiques
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOR tbl IN SELECT unnest(ARRAY[
        'employee', 'department', 'sys_user', 'sys_role',
        'competency', 'competency_category', 'competency_domain',
        'employee_skill', 'skill_evaluation', 'employee_wish',
        'career_ladder', 'career_ladder_step', 'employee_career_position',
        'interview', 'interview_campaign', 'interview_template',
        'key_person', 'objective', 'succession_plan', 'retention_plan',
        'development_plan', 'development_action',
        'internal_job_posting', 'job_application',
        'talent_review_campaign', 'talent_review_assessment',
        'risk_assessment_matrix', 'risk_assessment', 'mitigation_plan'
    ])
    LOOP
        EXECUTE format('
            DROP TRIGGER IF EXISTS trg_update_timestamp ON %I;
            CREATE TRIGGER trg_update_timestamp
            BEFORE UPDATE ON %I
            FOR EACH ROW EXECUTE FUNCTION update_updated_at();
        ', tbl, tbl);
    END LOOP;
END;
$$;

-- Triggers de notification cache
CREATE TRIGGER IF NOT EXISTS trg_notify_competency
AFTER INSERT OR UPDATE OR DELETE ON competency
FOR EACH ROW EXECUTE FUNCTION notify_cache_invalidation();

CREATE TRIGGER IF NOT EXISTS trg_notify_competency_category
AFTER INSERT OR UPDATE OR DELETE ON competency_category
FOR EACH ROW EXECUTE FUNCTION notify_cache_invalidation();

CREATE TRIGGER IF NOT EXISTS trg_notify_competency_domain
AFTER INSERT OR UPDATE OR DELETE ON competency_domain
FOR EACH ROW EXECUTE FUNCTION notify_cache_invalidation();

-- ============================================================================
-- DONNÉES INITIALES
-- ============================================================================

-- Rôles système
INSERT INTO sys_role (code, name, description, permissions, is_system) VALUES
('ADMIN', 'Administrateur Système', 'Accès complet au système', '["*"]', true),
('RH_ADMIN', 'Administrateur RH', 'Gestion des référentiels et campagnes', '["competency:*", "campaign:*", "report:*"]', true),
('HRBP', 'HR Business Partner', 'Partenaire RH avec vue sur département', '["employee:read", "competency:read", "evaluation:*", "talent:*"]', true),
('MANAGER', 'Manager', 'Responsable d''équipe', '["team:*", "evaluation:write", "interview:*"]', true),
('EMPLOYEE', 'Collaborateur', 'Employé standard', '["profile:own", "competency:read", "evaluation:own"]', true),
('DIRECTION', 'Direction', 'Membre du comité de direction', '["dashboard:*", "report:*", "talent:read", "keyperson:*"]', true)
ON CONFLICT (code) DO NOTHING;

-- Catégories de compétences
INSERT INTO competency_category (code, name, description, color, display_order) VALUES
('HARD', 'Compétences Techniques', 'Compétences techniques et métier', '#3B82F6', 1),
('SOFT', 'Compétences Comportementales', 'Soft skills et savoir-être', '#10B981', 2),
('PRODUCT', 'Compétences Produit', 'Connaissance des produits et domaines métier', '#F59E0B', 3)
ON CONFLICT (code) DO NOTHING;

-- Templates d'entretiens
INSERT INTO interview_template (code, name, type, description) VALUES
('TPL-ANNUAL', 'Entretien Annuel Standard', 'annual', 'Template standard pour les entretiens annuels d''évaluation'),
('TPL-PRO', 'Entretien Professionnel', 'professional', 'Template pour les entretiens professionnels obligatoires'),
('TPL-MIDYEAR', 'Point Mi-Année', 'mid_year', 'Template pour les points d''avancement mi-année'),
('TPL-PROBATION', 'Fin de Période d''Essai', 'probation', 'Template pour les entretiens de fin de période d''essai')
ON CONFLICT (code) DO NOTHING;

-- Badges automatiques
INSERT INTO badge_auto_rule (badge_code, badge_name, badge_description, badge_icon, rule_type, rule_config) VALUES
('MENTOR_ACTIVE', 'Mentor Actif', 'Plus de 50h de mentoring', 'mentor.svg', 'HOURS_ACTIVITY', 
 '{"activity_type": "MENTORING", "min_hours": 50}'),
('TRAINER_CERTIFIED', 'Formateur Certifié', 'Plus de 30h de formation dispensée', 'trainer.svg', 'HOURS_ACTIVITY', 
 '{"activity_type": "TRAINER", "min_hours": 30}'),
('CODE_REVIEWER', 'Code Reviewer', 'Plus de 100 code reviews', 'reviewer.svg', 'HOURS_ACTIVITY', 
 '{"activity_type": "REVIEW", "min_hours": 100}'),
('SKILL_MASTER', 'Maître Technique', '10+ compétences niveau 4+', 'master.svg', 'SKILL_LEVEL', 
 '{"min_count": 10, "min_level": 4}'),
('EXPERT', 'Expert', '5+ compétences niveau 5', 'expert.svg', 'SKILL_LEVEL', 
 '{"min_count": 5, "min_level": 5}')
ON CONFLICT (badge_code) DO NOTHING;

-- Paramètres système
INSERT INTO sys_parameter (category, key, value, value_type, description) VALUES
('ODOO', 'API_URL', 'https://odoo.company.com/api/v1', 'STRING', 'URL de l''API Odoo'),
('ODOO', 'IMPORT_BATCH_SIZE', '1000', 'INTEGER', 'Taille des lots d''import'),
('ODOO', 'IMPORT_SCHEDULE', '0 2 * * *', 'CRON', 'Schedule import quotidien'),
('SECURITY', 'JWT_EXPIRATION_MINUTES', '60', 'INTEGER', 'Durée de vie JWT en minutes'),
('SECURITY', 'REFRESH_TOKEN_DAYS', '7', 'INTEGER', 'Durée de vie refresh token en jours'),
('SECURITY', 'MAX_LOGIN_ATTEMPTS', '5', 'INTEGER', 'Tentatives de connexion avant blocage'),
('SECURITY', 'LOCKOUT_DURATION_MINUTES', '30', 'INTEGER', 'Durée de blocage en minutes'),
('CACHE', 'COMPETENCY_TTL_HOURS', '24', 'INTEGER', 'TTL cache référentiel compétences'),
('CACHE', 'RBAC_TTL_HOURS', '1', 'INTEGER', 'TTL cache permissions RBAC'),
('EVALUATION', 'GAP_ALERT_THRESHOLD', '2', 'INTEGER', 'Seuil écart pour alerte'),
('EVALUATION', 'SKILL_PRACTICE_WEIGHT', '0.3', 'DECIMAL', 'Poids du score pratique'),
('PDI', 'BUDGET_APPROVAL_THRESHOLD', '5000', 'INTEGER', 'Seuil budget PDI nécessitant approbation'),
('MOBILITY', 'MIN_ADEQUACY_SCORE', '70', 'INTEGER', 'Score adéquation minimum pour candidature'),
('TALENT_REVIEW', 'MAX_STARS_PERCENT', '10', 'INTEGER', 'Pourcentage max de Stars dans 9-box'),
('TALENT_REVIEW', 'MAX_HP_PERCENT', '15', 'INTEGER', 'Pourcentage max de Hauts Potentiels'),
('RAM', 'HHI_CRITICAL_THRESHOLD', '0.70', 'DECIMAL', 'Seuil HHI critique'),
('RAM', 'HHI_WARNING_THRESHOLD', '0.50', 'DECIMAL', 'Seuil HHI attention'),
('RAM', 'ALERT_CRITICAL_DAYS', '30', 'INTEGER', 'Jours avant escalade alerte critique')
ON CONFLICT (category, key) DO NOTHING;

-- Mapping activités internes
INSERT INTO internal_activity_mapping (pattern, activity_type, impact_coefficient, description) VALUES
('Onboarding%', 'MENTORING', 1.5, 'Accompagnement nouveaux arrivants'),
('Suivi stagiaire%', 'MENTORING', 1.5, 'Encadrement stagiaires'),
('Coaching%', 'MENTORING', 1.5, 'Sessions de coaching'),
('Parrainage%', 'MENTORING', 1.5, 'Parrainage collaborateurs'),
('Mentorat%', 'MENTORING', 1.5, 'Programme de mentorat'),
('Formation%', 'TRAINER', 1.3, 'Animation de formations'),
('Training%', 'TRAINER', 1.3, 'Sessions de training'),
('Workshop%', 'TRAINER', 1.3, 'Animation workshops'),
('Code Review%', 'REVIEW', 1.2, 'Revue de code'),
('Review%', 'REVIEW', 1.2, 'Revue technique'),
('Support%', 'SUPPORT', 1.2, 'Support équipe')
ON CONFLICT DO NOTHING;

-- Configuration système
INSERT INTO system_config (key, value, description) VALUES
('VERSION', '8.1.0', 'Version du schéma de base de données'),
('INITIALIZED_AT', CURRENT_TIMESTAMP::TEXT, 'Date d''initialisation')
ON CONFLICT (key) DO UPDATE SET value = EXCLUDED.value, updated_at = CURRENT_TIMESTAMP;

-- Critères de potentiel par défaut
INSERT INTO reference_data (type, code, name, description) VALUES
('POTENTIAL_CRITERIA', 'LEARNING_AGILITY', 'Agilité d''apprentissage', 'Capacité à apprendre rapidement de nouvelles compétences'),
('POTENTIAL_CRITERIA', 'LEADERSHIP', 'Leadership', 'Capacité à inspirer et guider les autres'),
('POTENTIAL_CRITERIA', 'ADAPTABILITY', 'Adaptabilité', 'Capacité à s''adapter aux changements'),
('POTENTIAL_CRITERIA', 'AMBITION', 'Ambition', 'Motivation et désir d''évolution'),
('POTENTIAL_CRITERIA', 'STRATEGIC_VISION', 'Vision stratégique', 'Capacité à penser de manière stratégique')
ON CONFLICT DO NOTHING;

-- ============================================================================
-- COMMENTAIRES DE DOCUMENTATION
-- ============================================================================

COMMENT ON SCHEMA public IS 'EPM Backend Phases 1-4 Unified - v8.1.0';
COMMENT ON TABLE employee IS 'Référentiel des collaborateurs - Fondation';
COMMENT ON TABLE competency IS 'Référentiel des compétences - Epic 1';
COMMENT ON TABLE employee_skill IS 'Profil de compétences - Epic 2';
COMMENT ON TABLE employee_wish IS 'Souhaits et aspirations - Epic 4';
COMMENT ON TABLE interview IS 'Entretiens individuels - Epic 3';
COMMENT ON TABLE key_person IS 'Scoring et classification Key Persons - Epic 10';
COMMENT ON TABLE objective IS 'Objectifs SMART individuels - Epic 13';
COMMENT ON TABLE odoo_timesheet IS 'Import timesheets Odoo - Epic 11';
COMMENT ON TABLE career_ladder IS 'Career Ladders - Epic 12';
COMMENT ON TABLE development_plan IS 'Plans de développement individuel - Epic 5';
COMMENT ON TABLE internal_job_posting IS 'Postes ouverts en mobilité interne - Epic 6';
COMMENT ON TABLE talent_review_campaign IS 'Campagnes de revue des talents - Epic 7';
COMMENT ON TABLE risk_assessment_matrix IS 'Matrices de risques compétences - Epic 14';
