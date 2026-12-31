-- Dashboard and reporting query optimization (R4-06B).
-- Indexes back the management dashboard aggregations, recent software list,
-- unit distribution, technology distribution and technical debt report.

CREATE INDEX IF NOT EXISTS idx_software_active_status
    ON software (is_active, lifecycle_status);

CREATE INDEX IF NOT EXISTS idx_software_active_importance
    ON software (is_active, importance_level);

CREATE INDEX IF NOT EXISTS idx_software_active_created
    ON software (is_active, created_date DESC NULLS LAST, code ASC NULLS LAST);

CREATE INDEX IF NOT EXISTS idx_software_active_unit
    ON software (is_active, owner_unit);

CREATE INDEX IF NOT EXISTS idx_checklist_template_active
    ON checklist_template (is_active);

CREATE INDEX IF NOT EXISTS idx_software_technology_active
    ON software_technology (is_active, software_id, technology_id);

CREATE INDEX IF NOT EXISTS idx_technology_catalog_active
    ON technology_catalog (is_active);

CREATE INDEX IF NOT EXISTS idx_technical_debt_active_cost
    ON technical_debt (is_active, estimated_fix_cost DESC NULLS LAST);

CREATE INDEX IF NOT EXISTS idx_risks_score_status
    ON risks (risk_score DESC, status);
