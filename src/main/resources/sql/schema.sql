-- ============================================================================
-- Campus Placement Management System - Database Schema (MySQL 8, 3NF)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS campus_placement;
USE campus_placement;

-- Drop tables in reverse dependency order for clean re-runs
DROP TABLE IF EXISTS application_status_history;
DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS drives;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS officers;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS users;

-- ----------------------------------------------------------------------------
-- 1. USERS: Authentication credentials and role-based access
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(30)  NOT NULL,
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('STUDENT', 'PLACEMENT_OFFICER'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. STUDENTS: Academic profile linked 1-to-1 with a user account
-- ----------------------------------------------------------------------------
CREATE TABLE students (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id            BIGINT       NOT NULL,
    roll_number        VARCHAR(30)  NOT NULL,
    full_name          VARCHAR(120) NOT NULL,
    department         VARCHAR(80)  NOT NULL,
    graduation_year    INT          NOT NULL,
    tenth_percentage   DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    twelfth_percentage DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    ug_cgpa            DECIMAL(4,2) NOT NULL DEFAULT 0.00,
    ug_percentage      DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    active_backlogs    INT          NOT NULL DEFAULT 0,
    skills             VARCHAR(500),
    phone              VARCHAR(20),
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_students_user_id UNIQUE (user_id),
    CONSTRAINT uq_students_roll_number UNIQUE (roll_number),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_students_tenth CHECK (tenth_percentage BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_students_twelfth CHECK (twelfth_percentage BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_students_cgpa CHECK (ug_cgpa BETWEEN 0.00 AND 10.00),
    CONSTRAINT chk_students_ug_pct CHECK (ug_percentage BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_students_backlogs CHECK (active_backlogs >= 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. OFFICERS: Placement cell staff linked 1-to-1 with a user account
-- ----------------------------------------------------------------------------
CREATE TABLE officers (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    employee_id VARCHAR(30)  NOT NULL,
    full_name   VARCHAR(120) NOT NULL,
    department  VARCHAR(80)  NOT NULL,
    designation VARCHAR(100) NOT NULL,
    phone       VARCHAR(20),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_officers_user_id UNIQUE (user_id),
    CONSTRAINT uq_officers_employee_id UNIQUE (employee_id),
    CONSTRAINT fk_officers_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. COMPANIES: Recruiting organizations (separated from drives for 3NF)
-- ----------------------------------------------------------------------------
CREATE TABLE companies (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    industry    VARCHAR(100) NOT NULL,
    website     VARCHAR(255),
    location    VARCHAR(120) NOT NULL,
    description TEXT,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_companies_name UNIQUE (name)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. DRIVES: Campus recruitment drives with eligibility rules
-- ----------------------------------------------------------------------------
CREATE TABLE drives (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id            BIGINT       NOT NULL,
    created_by_officer_id BIGINT       NOT NULL,
    job_role              VARCHAR(150) NOT NULL,
    package_lpa           DECIMAL(6,2) NOT NULL,
    job_location          VARCHAR(120) NOT NULL,
    drive_date            DATE         NOT NULL,
    application_deadline  DATE         NOT NULL,
    min_tenth_pct         DECIMAL(5,2) NOT NULL DEFAULT 60.00,
    min_twelfth_pct       DECIMAL(5,2) NOT NULL DEFAULT 60.00,
    min_ug_pct            DECIMAL(5,2) NOT NULL DEFAULT 60.00,
    max_allowed_backlogs  INT          NOT NULL DEFAULT 0,
    status                VARCHAR(20)  NOT NULL DEFAULT 'OPEN',
    created_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_drives_company FOREIGN KEY (company_id)
        REFERENCES companies(id) ON DELETE RESTRICT,
    CONSTRAINT fk_drives_officer FOREIGN KEY (created_by_officer_id)
        REFERENCES officers(id) ON DELETE RESTRICT,
    CONSTRAINT chk_drives_package CHECK (package_lpa > 0),
    CONSTRAINT chk_drives_min_tenth CHECK (min_tenth_pct BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_drives_min_twelfth CHECK (min_twelfth_pct BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_drives_min_ug CHECK (min_ug_pct BETWEEN 0.00 AND 100.00),
    CONSTRAINT chk_drives_backlogs CHECK (max_allowed_backlogs >= 0),
    CONSTRAINT chk_drives_status CHECK (status IN ('OPEN', 'CLOSED'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. APPLICATIONS: Student applications to drives (unique per student & drive)
-- ----------------------------------------------------------------------------
CREATE TABLE applications (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id    BIGINT      NOT NULL,
    drive_id      BIGINT      NOT NULL,
    current_round VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    remarks       VARCHAR(500),
    applied_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    -- Prevents duplicate applications by the same student to the same drive
    CONSTRAINT uq_student_drive UNIQUE (student_id, drive_id),
    CONSTRAINT fk_applications_student FOREIGN KEY (student_id)
        REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_applications_drive FOREIGN KEY (drive_id)
        REFERENCES drives(id) ON DELETE CASCADE,
    CONSTRAINT chk_applications_round CHECK (
        current_round IN ('APPLIED', 'APTITUDE', 'TECHNICAL', 'INTERVIEW', 'SELECTED', 'REJECTED')
    )
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. APPLICATION_STATUS_HISTORY: Audit trail of every round transition
-- ----------------------------------------------------------------------------
CREATE TABLE application_status_history (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id        BIGINT      NOT NULL,
    from_round            VARCHAR(30),
    to_round              VARCHAR(30) NOT NULL,
    changed_by_officer_id BIGINT,
    remarks               VARCHAR(500),
    changed_at            TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_history_application FOREIGN KEY (application_id)
        REFERENCES applications(id) ON DELETE CASCADE,
    CONSTRAINT fk_history_officer FOREIGN KEY (changed_by_officer_id)
        REFERENCES officers(id) ON DELETE SET NULL,
    CONSTRAINT chk_history_to_round CHECK (
        to_round IN ('APPLIED', 'APTITUDE', 'TECHNICAL', 'INTERVIEW', 'SELECTED', 'REJECTED')
    )
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- INDEXES on frequently queried columns (joins, filters, and reports)
-- ----------------------------------------------------------------------------
CREATE INDEX idx_users_role
    ON users(role);

CREATE INDEX idx_students_eligibility
    ON students(tenth_percentage, twelfth_percentage, ug_percentage, active_backlogs);

CREATE INDEX idx_drives_status_deadline
    ON drives(status, application_deadline);

CREATE INDEX idx_drives_company_id
    ON drives(company_id);

CREATE INDEX idx_applications_drive_round
    ON applications(drive_id, current_round);

CREATE INDEX idx_applications_student_id
    ON applications(student_id);

CREATE INDEX idx_history_application_changed
    ON application_status_history(application_id, changed_at);
