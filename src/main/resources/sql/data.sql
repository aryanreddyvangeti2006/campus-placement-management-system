-- ============================================================================
-- Campus Placement Management System - Sample Seed Data
-- ============================================================================
-- Demo password for ALL seeded users: Password@123
-- BCrypt hash (cost 10): $2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.
-- ============================================================================

USE campus_placement;

-- ----------------------------------------------------------------------------
-- 1. USERS (2 Placement Officers + 20 Students)
-- ----------------------------------------------------------------------------
INSERT INTO users (id, email, password_hash, role, is_active) VALUES
(1,  'officer1@campus.edu',   '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'PLACEMENT_OFFICER', TRUE),
(2,  'officer2@campus.edu',   '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'PLACEMENT_OFFICER', TRUE),
(3,  'aarav.sharma@campus.edu',    '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(4,  'ananya.iyer@campus.edu',     '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(5,  'rohan.verma@campus.edu',     '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(6,  'priya.nair@campus.edu',      '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(7,  'karthik.reddy@campus.edu',   '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(8,  'sneha.patel@campus.edu',     '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(9,  'vikram.singh@campus.edu',    '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(10, 'meera.krishnan@campus.edu',  '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(11, 'arjun.menon@campus.edu',     '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(12, 'divya.kulkarni@campus.edu',  '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(13, 'aditya.joshi@campus.edu',    '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(14, 'pooja.deshmukh@campus.edu',  '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(15, 'nikhil.gupta@campus.edu',    '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(16, 'ishita.bansal@campus.edu',   '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(17, 'rahul.choudhary@campus.edu', '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(18, 'kavya.rao@campus.edu',       '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(19, 'siddharth.das@campus.edu',   '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(20, 'tanvi.mehta@campus.edu',     '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(21, 'manish.tiwari@campus.edu',   '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE),
(22, 'riya.sen@campus.edu',        '$2a$10$F4zH.LETewHBMSBgKAZPXO.OfWP68IW7qI93t/wc0sibMf9plsEA.', 'STUDENT', TRUE);

-- ----------------------------------------------------------------------------
-- 2. OFFICERS (2 Placement Officers)
-- ----------------------------------------------------------------------------
INSERT INTO officers (id, user_id, employee_id, full_name, department, designation, phone) VALUES
(1, 1, 'TPO-101', 'Dr. Rajeshwari Menon', 'Training & Placement', 'Chief Placement Officer', '9845011101'),
(2, 2, 'TPO-102', 'Suresh Babu N',        'Training & Placement', 'Assistant Placement Officer', '9845011102');

-- ----------------------------------------------------------------------------
-- 3. STUDENTS (20 Students with diverse academic profiles & backlogs)
-- ----------------------------------------------------------------------------
INSERT INTO students (
    id, user_id, roll_number, full_name, department, graduation_year,
    tenth_percentage, twelfth_percentage, ug_cgpa, ug_percentage, active_backlogs, skills, phone
) VALUES
(1,  3,  '21CS001', 'Aarav Sharma',     'CSE', 2027, 92.40, 89.60, 8.85, 83.50, 0, 'Java, Spring Boot, MySQL, REST APIs', '9001000001'),
(2,  4,  '21CS002', 'Ananya Iyer',      'CSE', 2027, 94.00, 91.20, 9.10, 86.00, 0, 'Java, Python, SQL, Microservices', '9001000002'),
(3,  5,  '21CS003', 'Rohan Verma',      'CSE', 2027, 78.50, 76.00, 7.60, 71.00, 0, 'Java, JDBC, MySQL, HTML, CSS', '9001000003'),
(4,  6,  '21CS004', 'Priya Nair',       'CSE', 2027, 86.00, 84.50, 8.40, 79.00, 0, 'Java, Spring Boot, JPA, JavaScript', '9001000004'),
(5,  7,  '21IT005', 'Karthik Reddy',    'IT',  2027, 81.20, 79.80, 7.95, 74.50, 0, 'Java, SQL, Git, Unit Testing', '9001000005'),
(6,  8,  '21IT006', 'Sneha Patel',      'IT',  2027, 88.60, 85.00, 8.55, 80.50, 0, 'Java, Spring MVC, Oracle SQL, Docker', '9001000006'),
(7,  9,  '21IT007', 'Vikram Singh',     'IT',  2027, 72.00, 68.50, 6.90, 64.00, 1, 'Core Java, MySQL, Linux', '9001000007'),
(8,  10, '21EC008', 'Meera Krishnan',   'ECE', 2027, 90.20, 88.40, 8.60, 81.00, 0, 'Java, C++, SQL, Embedded Systems', '9001000008'),
(9,  11, '21EC009', 'Arjun Menon',      'ECE', 2027, 74.00, 71.20, 7.20, 67.00, 0, 'Java, SQL, Data Structures', '9001000009'),
(10, 12, '21CS010', 'Divya Kulkarni',   'CSE', 2027, 83.40, 80.00, 8.10, 76.00, 0, 'Java, Spring Boot, MySQL, JUnit', '9001000010'),
(11, 13, '21CS011', 'Aditya Joshi',     'CSE', 2027, 69.50, 65.00, 6.80, 63.00, 0, 'Java, HTML, CSS, SQL', '9001000011'),
(12, 14, '21IT012', 'Pooja Deshmukh',   'IT',  2027, 77.00, 74.50, 7.75, 72.50, 0, 'Java, SQL, JavaScript, Postman', '9001000012'),
(13, 15, '21EC013', 'Nikhil Gupta',     'ECE', 2027, 64.00, 62.50, 6.60, 61.00, 1, 'Core Java, SQL, Networking', '9001000013'),
(14, 16, '21CS014', 'Ishita Bansal',    'CSE', 2027, 91.00, 90.50, 8.95, 84.50, 0, 'Java, Spring Boot, PostgreSQL, REST', '9001000014'),
(15, 17, '21ME015', 'Rahul Choudhary',  'MECH',2027, 66.00, 61.00, 6.55, 60.50, 0, 'Python, SQL, Excel, Java Basics', '9001000015'),
(16, 18, '21CS016', 'Kavya Rao',        'CSE', 2027, 85.00, 82.00, 8.20, 77.00, 0, 'Java, Hibernate, MySQL, JavaScript', '9001000016'),
(17, 19, '21IT017', 'Siddharth Das',    'IT',  2027, 79.00, 58.00, 7.10, 66.00, 0, 'Java, MySQL, HTML5', '9001000017'), -- 12th < 60% (ineligible for most)
(18, 20, '21EC018', 'Tanvi Mehta',      'ECE', 2027, 84.50, 81.00, 8.05, 75.50, 0, 'Java, SQL, Spring Data JPA', '9001000018'), -- 0 apps
(19, 21, '21CS019', 'Manish Tiwari',    'CSE', 2027, 62.00, 60.50, 6.40, 59.00, 2, 'Core Java, Basic SQL', '9001000019'),      -- 0 apps, 2 backlogs, <60% UG
(20, 22, '21IT020', 'Riya Sen',         'IT',  2027, 87.20, 83.40, 8.30, 78.00, 0, 'Java, Spring Boot, MySQL, CSS3', '9001000020'); -- 0 apps

-- ----------------------------------------------------------------------------
-- 4. COMPANIES (5 Companies)
-- ----------------------------------------------------------------------------
INSERT INTO companies (id, name, industry, website, location, description) VALUES
(1, 'Infosys Limited',               'IT Services & Consulting', 'https://www.infosys.com',   'Bengaluru', 'Global leader in next-generation digital services and consulting.'),
(2, 'Tata Consultancy Services',     'IT Services & Consulting', 'https://www.tcs.com',       'Mumbai',    'Enterprise IT services, consulting, and business solutions organization.'),
(3, 'Cognizant Technology Solutions','IT Services & Consulting', 'https://www.cognizant.com', 'Chennai',   'Technology services firm specializing in digital engineering and cloud.'),
(4, 'Zoho Corporation',              'SaaS & Product',           'https://www.zoho.com',      'Chennai',   'Indian multinational technology company building cloud business software.'),
(5, 'Accenture India',               'Consulting & Technology',  'https://www.accenture.com', 'Hyderabad', 'Global professional services company with digital, cloud, and security capabilities.');

-- ----------------------------------------------------------------------------
-- 5. DRIVES (8 Recruitment Drives: 6 OPEN, 2 CLOSED)
-- ----------------------------------------------------------------------------
INSERT INTO drives (
    id, company_id, created_by_officer_id, job_role, package_lpa, job_location,
    drive_date, application_deadline, min_tenth_pct, min_twelfth_pct, min_ug_pct,
    max_allowed_backlogs, status
) VALUES
(1, 1, 1, 'Systems Engineer',             3.60, 'Mysuru / Bengaluru', '2027-02-25', '2027-02-15', 60.00, 60.00, 60.00, 0, 'OPEN'),
(2, 1, 1, 'Specialist Programmer',        9.50, 'Bengaluru',          '2027-03-08', '2027-02-28', 75.00, 75.00, 75.00, 0, 'OPEN'),
(3, 2, 1, 'Assistant System Engineer',    3.36, 'Pune / Chennai',     '2027-02-10', '2027-01-30', 60.00, 60.00, 60.00, 1, 'OPEN'),
(4, 2, 2, 'TCS Digital Developer',        7.00, 'Hyderabad',          '2026-11-20', '2026-11-15', 70.00, 70.00, 70.00, 0, 'CLOSED'),
(5, 3, 2, 'Programmer Analyst Trainee',   4.00, 'Chennai / Coimbatore','2027-03-15', '2027-03-05', 60.00, 60.00, 60.00, 0, 'OPEN'),
(6, 4, 1, 'Software Developer',           8.40, 'Chennai',            '2027-03-20', '2027-03-10', 65.00, 65.00, 70.00, 0, 'OPEN'),
(7, 5, 2, 'Associate Software Engineer',  4.50, 'Hyderabad / Pune',   '2027-03-01', '2027-02-20', 60.00, 60.00, 60.00, 1, 'OPEN'),
(8, 5, 2, 'Cloud & Data Analyst',         6.50, 'Bengaluru',          '2026-12-01', '2026-11-25', 65.00, 65.00, 65.00, 0, 'CLOSED');

-- ----------------------------------------------------------------------------
-- 6. APPLICATIONS (24 Applications across 8 drives; students 18, 19, 20 have 0)
-- ----------------------------------------------------------------------------
INSERT INTO applications (id, student_id, drive_id, current_round, remarks) VALUES
-- Drive 1: Infosys Systems Engineer (5 apps)
(1,  1,  1, 'SELECTED',  'Strong Java fundamentals and SQL joins'),
(2,  3,  1, 'INTERVIEW', 'Cleared aptitude and technical rounds'),
(3,  5,  1, 'TECHNICAL', 'Aptitude score 84%'),
(4,  9,  1, 'APTITUDE',  'Shortlisted for online test'),
(5,  11, 1, 'REJECTED',  'Did not clear technical round'),

-- Drive 2: Infosys Specialist Programmer (3 apps)
(6,  2,  2, 'SELECTED',  'Solved both coding problems cleanly'),
(7,  14, 2, 'INTERVIEW', 'Final HR + technical panel scheduled'),
(8,  4,  2, 'TECHNICAL', 'Shortlisted after coding round'),

-- Drive 3: TCS Assistant System Engineer (4 apps)
(9,  7,  3, 'APTITUDE',  'Allowed under 1 backlog rule'),
(10, 12, 3, 'TECHNICAL', 'Good communication and SQL basics'),
(11, 13, 3, 'APPLIED',   'Application submitted'),
(12, 15, 3, 'REJECTED',  'Aptitude cut-off not met'),

-- Drive 4: TCS Digital Developer - CLOSED (3 apps)
(13, 1,  4, 'REJECTED',  'Technical round feedback: review Spring Boot'),
(14, 6,  4, 'SELECTED',  'Offer letter issued'),
(15, 10, 4, 'SELECTED',  'Offer letter issued'),

-- Drive 5: Cognizant PAT (4 apps)
(16, 4,  5, 'INTERVIEW', 'Cleared coding + Java assessment'),
(17, 5,  5, 'APPLIED',   'Application submitted'),
(18, 10, 5, 'APTITUDE',  'Test scheduled next week'),
(19, 16, 5, 'TECHNICAL', 'Passed aptitude test'),

-- Drive 6: Zoho Software Developer (2 apps)
(20, 2,  6, 'TECHNICAL', 'Cleared programming round 1'),
(21, 8,  6, 'APPLIED',   'Application submitted'),

-- Drive 7: Accenture ASE (1 app)
(22, 7,  7, 'APPLIED',   'Application submitted'),

-- Drive 8: Accenture Cloud & Data Analyst - CLOSED (2 apps)
(23, 6,  8, 'REJECTED',  'Withdrew after TCS Digital selection'),
(24, 14, 8, 'SELECTED',  'Selected for Bengaluru location');

-- ----------------------------------------------------------------------------
-- 7. APPLICATION_STATUS_HISTORY (Audit log of round progression)
-- ----------------------------------------------------------------------------
INSERT INTO application_status_history (application_id, from_round, to_round, changed_by_officer_id, remarks) VALUES
-- App 1: Aarav -> Infosys SE -> SELECTED
(1, NULL,        'APPLIED',   NULL, 'Student applied to drive'),
(1, 'APPLIED',   'APTITUDE',  1,    'Shortlisted for aptitude test'),
(1, 'APTITUDE',  'TECHNICAL', 1,    'Cleared aptitude test'),
(1, 'TECHNICAL', 'INTERVIEW', 1,    'Cleared technical interview'),
(1, 'INTERVIEW', 'SELECTED',  1,    'Strong Java fundamentals and SQL joins'),

-- App 2: Rohan -> Infosys SE -> INTERVIEW
(2, NULL,        'APPLIED',   NULL, 'Student applied to drive'),
(2, 'APPLIED',   'APTITUDE',  1,    'Shortlisted for aptitude test'),
(2, 'APTITUDE',  'TECHNICAL', 1,    'Cleared aptitude test'),
(2, 'TECHNICAL', 'INTERVIEW', 1,    'Cleared aptitude and technical rounds'),

-- App 6: Ananya -> Infosys SP -> SELECTED
(6, NULL,        'APPLIED',   NULL, 'Student applied to drive'),
(6, 'APPLIED',   'APTITUDE',  1,    'Shortlisted for coding assessment'),
(6, 'APTITUDE',  'TECHNICAL', 1,    'Top 5% in coding test'),
(6, 'TECHNICAL', 'INTERVIEW', 1,    'Cleared system design interview'),
(6, 'INTERVIEW', 'SELECTED',  1,    'Solved both coding problems cleanly'),

-- App 14: Sneha -> TCS Digital -> SELECTED
(14, NULL,        'APPLIED',   NULL, 'Student applied to drive'),
(14, 'APPLIED',   'APTITUDE',  2,    'Shortlisted for TCS Digital test'),
(14, 'APTITUDE',  'TECHNICAL', 2,    'Cleared digital test'),
(14, 'TECHNICAL', 'INTERVIEW', 2,    'Recommended by tech panel'),
(14, 'INTERVIEW', 'SELECTED',  2,    'Offer letter issued'),

-- App 15: Divya -> TCS Digital -> SELECTED
(15, NULL,        'APPLIED',   NULL, 'Student applied to drive'),
(15, 'APPLIED',   'APTITUDE',  2,    'Shortlisted for TCS Digital test'),
(15, 'APTITUDE',  'TECHNICAL', 2,    'Cleared digital test'),
(15, 'TECHNICAL', 'INTERVIEW', 2,    'Cleared technical round'),
(15, 'INTERVIEW', 'SELECTED',  2,    'Offer letter issued'),

-- App 24: Ishita -> Accenture Cloud -> SELECTED
(24, NULL,        'APPLIED',   NULL, 'Student applied to drive'),
(24, 'APPLIED',   'APTITUDE',  2,    'Shortlisted for assessment'),
(24, 'APTITUDE',  'TECHNICAL', 2,    'Cleared SQL & cloud test'),
(24, 'TECHNICAL', 'INTERVIEW', 2,    'Cleared technical panel'),
(24, 'INTERVIEW', 'SELECTED',  2,    'Selected for Bengaluru location');
