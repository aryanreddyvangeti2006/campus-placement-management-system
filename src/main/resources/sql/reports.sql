-- ============================================================================
-- Campus Placement Management System - Reporting Queries & EXPLAIN Demo
-- ============================================================================

USE campus_placement;

-- ----------------------------------------------------------------------------
-- REPORT 1: Applications per drive (INNER JOIN + LEFT JOIN + GROUP BY)
-- Shows every drive (even with 0 applications) and round counts.
-- ----------------------------------------------------------------------------
SELECT
    d.id           AS drive_id,
    c.name         AS company_name,
    d.job_role     AS job_role,
    d.package_lpa  AS package_lpa,
    d.status       AS drive_status,
    COUNT(a.id)    AS total_applicants,
    SUM(CASE WHEN a.current_round IN ('APTITUDE', 'TECHNICAL', 'INTERVIEW') THEN 1 ELSE 0 END) AS shortlisted_count,
    SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) AS selected_count,
    SUM(CASE WHEN a.current_round = 'REJECTED' THEN 1 ELSE 0 END) AS rejected_count
FROM drives d
INNER JOIN companies c ON d.company_id = c.id
LEFT JOIN applications a ON d.id = a.drive_id
GROUP BY d.id, c.name, d.job_role, d.package_lpa, d.status
ORDER BY total_applicants DESC, d.id ASC;

-- ----------------------------------------------------------------------------
-- REPORT 2: Selection ratio per company (LEFT JOIN + GROUP BY + HAVING)
-- HAVING filters to companies that have received at least 1 application.
-- ----------------------------------------------------------------------------
SELECT
    c.id       AS company_id,
    c.name     AS company_name,
    c.industry AS industry,
    COUNT(DISTINCT d.id) AS total_drives,
    COUNT(a.id)          AS total_applicants,
    SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) AS total_selected,
    ROUND(
        SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) * 100.0
        / NULLIF(COUNT(a.id), 0),
        2
    ) AS selection_ratio_pct
FROM companies c
LEFT JOIN drives d ON c.id = d.company_id
LEFT JOIN applications a ON d.id = a.drive_id
GROUP BY c.id, c.name, c.industry
HAVING COUNT(a.id) >= 1
ORDER BY selection_ratio_pct DESC, total_selected DESC;

-- ----------------------------------------------------------------------------
-- REPORT 3A: Students with no applications (LEFT JOIN anti-join pattern)
-- ----------------------------------------------------------------------------
SELECT
    s.id,
    s.roll_number,
    s.full_name,
    u.email,
    s.department,
    s.ug_percentage,
    s.active_backlogs
FROM students s
INNER JOIN users u ON s.user_id = u.id
LEFT JOIN applications a ON s.id = a.student_id
WHERE a.id IS NULL
ORDER BY s.roll_number ASC;

-- ----------------------------------------------------------------------------
-- REPORT 3B: Students with no applications (Sub-query with NOT EXISTS)
-- Useful to compare with LEFT JOIN in interviews.
-- ----------------------------------------------------------------------------
SELECT
    s.id,
    s.roll_number,
    s.full_name,
    s.department,
    s.ug_percentage
FROM students s
WHERE NOT EXISTS (
    SELECT 1
    FROM applications a
    WHERE a.student_id = s.id
)
ORDER BY s.roll_number ASC;

-- ----------------------------------------------------------------------------
-- REPORT 4: Top 5 drives by applicants (GROUP BY + HAVING + ORDER BY + LIMIT)
-- ----------------------------------------------------------------------------
SELECT
    d.id          AS drive_id,
    c.name        AS company_name,
    d.job_role    AS job_role,
    d.package_lpa AS package_lpa,
    COUNT(a.id)   AS total_applicants,
    SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) AS selected_count
FROM drives d
INNER JOIN companies c ON d.company_id = c.id
LEFT JOIN applications a ON d.id = a.drive_id
GROUP BY d.id, c.name, d.job_role, d.package_lpa
HAVING COUNT(a.id) > 0
ORDER BY total_applicants DESC, d.package_lpa DESC
LIMIT 5;

-- ----------------------------------------------------------------------------
-- BONUS SUB-QUERY REPORT: Drives with above-average applicant count
-- Demonstrates a scalar sub-query in HAVING.
-- ----------------------------------------------------------------------------
SELECT
    d.id        AS drive_id,
    c.name      AS company_name,
    d.job_role  AS job_role,
    COUNT(a.id) AS total_applicants
FROM drives d
INNER JOIN companies c ON d.company_id = c.id
LEFT JOIN applications a ON d.id = a.drive_id
GROUP BY d.id, c.name, d.job_role
HAVING COUNT(a.id) > (
    SELECT AVG(app_count)
    FROM (
        SELECT COUNT(a2.id) AS app_count
        FROM drives d2
        LEFT JOIN applications a2 ON d2.id = a2.drive_id
        GROUP BY d2.id
    ) AS drive_counts
)
ORDER BY total_applicants DESC;

-- ============================================================================
-- EXPLAIN EXAMPLE: Before and After Index on students eligibility columns
-- ============================================================================
-- Query under test: Find students eligible for a high-cutoff drive (75%+, 0 backlogs).
-- (We test on idx_students_eligibility because it has no FK constraint blocking DROP INDEX.)
--
-- STEP 1 (BEFORE index):
--   DROP INDEX idx_students_eligibility ON students;
--   EXPLAIN
--   SELECT id, roll_number, full_name, ug_percentage
--   FROM students
--   WHERE tenth_percentage >= 75.00
--     AND twelfth_percentage >= 75.00
--     AND ug_percentage >= 75.00
--     AND active_backlogs <= 0;
--
-- Expected output BEFORE index:
--   +----+-------------+----------+------+---------------+------+---------+------+------+-------------+
--   | id | select_type | table    | type | possible_keys | key  | key_len | ref  | rows | Extra       |
--   +----+-------------+----------+------+---------------+------+---------+------+------+-------------+
--   |  1 | SIMPLE      | students | ALL  | NULL          | NULL | NULL    | NULL |   20 | Using where |
--   +----+-------------+----------+------+---------------+------+---------+------+------+-------------+
--   Note: type = ALL means MySQL performs a full table scan across all rows.
--
-- STEP 2 (AFTER adding composite index):
--   CREATE INDEX idx_students_eligibility
--       ON students(tenth_percentage, twelfth_percentage, ug_percentage, active_backlogs);
--   EXPLAIN
--   SELECT id, roll_number, full_name, ug_percentage
--   FROM students
--   WHERE tenth_percentage >= 75.00
--     AND twelfth_percentage >= 75.00
--     AND ug_percentage >= 75.00
--     AND active_backlogs <= 0;
--
-- Expected output AFTER index:
--   +----+-------------+----------+-------+--------------------------+--------------------------+---------+------+------+-----------------------+
--   | id | select_type | table    | type  | possible_keys            | key                      | key_len | ref  | rows | Extra                 |
--   +----+-------------+----------+-------+--------------------------+--------------------------+---------+------+------+-----------------------+
--   |  1 | SIMPLE      | students | range | idx_students_eligibility | idx_students_eligibility | 3       | NULL |   10 | Using index condition |
--   +----+-------------+----------+-------+--------------------------+--------------------------+---------+------+------+-----------------------+
--   What changed:
--   1) type changed from ALL (full table scan) to range (B-Tree index range scan).
--   2) key changed from NULL to idx_students_eligibility.
--   3) Extra shows "Using index condition" (Index Condition Pushdown evaluates the cutoff
--      filters inside the storage engine before reading full table rows), cutting rows examined.
--   (Note: On very small seed tables of 20 rows, MySQL's optimizer may still pick ALL unless
--    FORCE INDEX(idx_students_eligibility) is used, or once the table grows to hundreds+ rows.)
-- ============================================================================
