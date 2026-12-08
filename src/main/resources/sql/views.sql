-- ============================================================================
-- Campus Placement Management System - SQL Views (MySQL 8, ANSI SQL)
-- ============================================================================

USE campus_placement;

-- ----------------------------------------------------------------------------
-- VIEW 1: eligible_students_view
-- Pairs every OPEN drive with every active student who meets all 4 criteria:
-- 10th %, 12th %, UG %, and standing backlogs <= max_allowed_backlogs.
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW eligible_students_view AS
SELECT
    d.id                 AS drive_id,
    c.name               AS company_name,
    d.job_role           AS job_role,
    d.package_lpa        AS package_lpa,
    d.application_deadline,
    s.id                 AS student_id,
    s.roll_number        AS roll_number,
    s.full_name          AS student_name,
    u.email              AS student_email,
    s.department         AS department,
    s.tenth_percentage   AS tenth_percentage,
    s.twelfth_percentage AS twelfth_percentage,
    s.ug_percentage      AS ug_percentage,
    s.active_backlogs    AS active_backlogs
FROM drives d
INNER JOIN companies c ON d.company_id = c.id
INNER JOIN students s
    ON s.tenth_percentage >= d.min_tenth_pct
   AND s.twelfth_percentage >= d.min_twelfth_pct
   AND s.ug_percentage >= d.min_ug_pct
   AND s.active_backlogs <= d.max_allowed_backlogs
INNER JOIN users u ON s.user_id = u.id
WHERE d.status = 'OPEN'
  AND u.is_active = TRUE;

-- ----------------------------------------------------------------------------
-- VIEW 2: drive_summary_view
-- Summarizes total applicants and per-round breakdown for every drive.
-- Uses LEFT JOIN so drives with 0 applicants are still included.
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW drive_summary_view AS
SELECT
    d.id                   AS drive_id,
    c.name                 AS company_name,
    d.job_role             AS job_role,
    d.package_lpa          AS package_lpa,
    d.drive_date           AS drive_date,
    d.application_deadline AS application_deadline,
    d.status               AS drive_status,
    COUNT(a.id)            AS total_applicants,
    SUM(CASE WHEN a.current_round = 'APPLIED'   THEN 1 ELSE 0 END) AS applied_count,
    SUM(CASE WHEN a.current_round = 'APTITUDE'  THEN 1 ELSE 0 END) AS aptitude_count,
    SUM(CASE WHEN a.current_round = 'TECHNICAL' THEN 1 ELSE 0 END) AS technical_count,
    SUM(CASE WHEN a.current_round = 'INTERVIEW' THEN 1 ELSE 0 END) AS interview_count,
    SUM(CASE WHEN a.current_round = 'SELECTED'  THEN 1 ELSE 0 END) AS selected_count,
    SUM(CASE WHEN a.current_round = 'REJECTED'  THEN 1 ELSE 0 END) AS rejected_count
FROM drives d
INNER JOIN companies c ON d.company_id = c.id
LEFT JOIN applications a ON d.id = a.drive_id
GROUP BY
    d.id, c.name, d.job_role, d.package_lpa,
    d.drive_date, d.application_deadline, d.status;

-- ----------------------------------------------------------------------------
-- VIEW 3: selection_report_view
-- Company-level hiring funnel and selection ratio percentage.
-- ----------------------------------------------------------------------------
CREATE OR REPLACE VIEW selection_report_view AS
SELECT
    c.id       AS company_id,
    c.name     AS company_name,
    c.industry AS industry,
    COUNT(DISTINCT d.id) AS total_drives,
    COUNT(a.id)          AS total_applicants,
    SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) AS total_selected,
    COALESCE(
        ROUND(
            SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) * 100.0
            / NULLIF(COUNT(a.id), 0),
            2
        ),
        0.00
    ) AS selection_ratio_pct
FROM companies c
LEFT JOIN drives d ON c.id = d.company_id
LEFT JOIN applications a ON d.id = a.drive_id
GROUP BY c.id, c.name, c.industry;
