# Campus Placement Management System

A full-stack **Campus Placement Management System** built with **Java 17, Spring Boot 3, MySQL 8, HTML5/CSS3/Vanilla JavaScript, and JUnit 5 + Mockito**. Built with a layered architecture, a 3NF relational database, Stream-based eligibility checks, and SQL-driven placement analytics.

---

## Features and Tech

### Tech Stack
- **Backend:** Java 17, Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Bean Validation, `spring-security-crypto` BCrypt)
- **Database:** MySQL 8 (3NF schema, `CHECK` constraints, `UNIQUE` constraints, composite indexes, SQL views, ANSI SQL reports)
- **Frontend:** Plain HTML5, CSS3 (Flexbox & Grid), Vanilla JavaScript (`fetch` API)
- **Testing:** JUnit 5 + Mockito

### Core Features
1. **Role-Based Authentication (`STUDENT` & `PLACEMENT_OFFICER`):** BCrypt password hashing (`BCryptPasswordEncoder`) with server-side `HttpSession` management.
2. **Student Portal:** Register/sign in, update academic profile (10th %, 12th %, UG CGPA/%, active backlogs, skills), view open drives with real-time eligibility status & clear failure reasons, apply (with duplicate protection), and track round-by-round application history.
3. **Officer Console:** Add companies, create/edit/close placement drives, inspect eligible students per drive, view applicants filtered by round, advance or reject candidates (`APPLIED → APTITUDE → TECHNICAL → INTERVIEW → SELECTED / REJECTED`) with full `application_status_history` audit logging.
4. **SQL-Driven Placement Reports:** Applications per drive, selection ratio per company, students with zero applications, and top 5 drives by applicants.

### Architecture Highlights
- **7 Normalized Tables (3NF):** `users`, `students`, `officers`, `companies`, `drives`, `applications` (`UNIQUE(student_id, drive_id)`), and `application_status_history`.
- **3 SQL Views:** `eligible_students_view`, `drive_summary_view`, `selection_report_view`.
- **OOP & Polymorphism:** `EligibilityRule` interface with `PercentageEligibilityRule`, `BacklogEligibilityRule`, and `DriveAvailabilityRule` evaluated via Java Streams in `EligibilityEvaluator`.
- **Global Error Handling:** `@RestControllerAdvice` (`GlobalExceptionHandler`) returning structured JSON for `EligibilityException`, `DuplicateApplicationException`, `ResourceNotFoundException`, `InvalidRoundTransitionException`, and Bean Validation errors.

---

## Database Setup Order

Ensure MySQL 8 is running, then execute the SQL scripts in this exact order:

```bash
mysql -u root -p < "src/main/resources/sql/schema.sql"
mysql -u root -p campus_placement < "src/main/resources/sql/data.sql"
mysql -u root -p campus_placement < "src/main/resources/sql/views.sql"
mysql -u root -p campus_placement < "src/main/resources/sql/reports.sql"
```

---

## Application Setup & Run

1. Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` and set your MySQL password:
   ```properties
   spring.datasource.password=YOUR_MYSQL_PASSWORD
   ```
   *(Or set the `DB_PASSWORD` environment variable. `application-local.properties` is gitignored.)*
2. Run the unit tests (18 JUnit 5 + Mockito tests):
   ```bash
   mvn test
   ```
3. Start the application:
   ```bash
   mvn spring-boot:run
   ```
4. Open the web portal in your browser:
   ```text
   http://localhost:8080
   ```

---

## Seeded Test Logins

All seeded accounts use the password: **`Password@123`**

| Role | Email | Notes |
|---|---|---|
| `PLACEMENT_OFFICER` | `officer1@campus.edu` | Chief Placement Officer |
| `STUDENT` | `aarav.sharma@campus.edu` | High academic scores (eligible for all open drives) |
| `STUDENT` | `siddharth.das@campus.edu` | 12th % is `58.00` (demonstrates eligibility failure reason) |
| `STUDENT` | `tanvi.mehta@campus.edu` | 0 applications (appears in "Students with no applications" report) |

---

## REST API Endpoints (23 Endpoints)

| Method | URL | Role | Purpose |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new student and start session |
| `POST` | `/api/auth/login` | Public | Authenticate user (BCrypt) and start session |
| `POST` | `/api/auth/logout` | Authenticated | Invalidate current `HttpSession` |
| `GET` | `/api/auth/me` | Authenticated | Get currently logged-in user summary |
| `GET` | `/api/students/me` | `STUDENT` | Fetch own academic profile |
| `PUT` | `/api/students/me` | `STUDENT` | Update marks, CGPA, backlogs, skills |
| `GET` | `/api/students` | `PLACEMENT_OFFICER` | List all registered students |
| `GET` | `/api/companies` | Authenticated | List all companies |
| `POST` | `/api/companies` | `PLACEMENT_OFFICER` | Add a new recruiting company |
| `GET` | `/api/drives` | Authenticated | List drives (students see eligibility flags & reasons) |
| `GET` | `/api/drives/{id}` | Authenticated | Fetch single drive details |
| `POST` | `/api/drives` | `PLACEMENT_OFFICER` | Create a new recruitment drive |
| `PUT` | `/api/drives/{id}` | `PLACEMENT_OFFICER` | Edit an existing drive |
| `PATCH` | `/api/drives/{id}/close` | `PLACEMENT_OFFICER` | Close a drive to new applications |
| `GET` | `/api/drives/{id}/eligible-students` | `PLACEMENT_OFFICER` | List all students meeting drive cutoffs |
| `POST` | `/api/applications` | `STUDENT` | Apply to an open, eligible drive |
| `GET` | `/api/applications/my` | `STUDENT` | View own applications and round history |
| `GET` | `/api/applications/drive/{driveId}` | `PLACEMENT_OFFICER` | View drive applicants (optional `?round=`) |
| `PATCH` | `/api/applications/{id}/round` | `PLACEMENT_OFFICER` | Advance or reject applicant & log history |
| `GET` | `/api/reports/applications-per-drive` | `PLACEMENT_OFFICER` | Applications & round counts per drive |
| `GET` | `/api/reports/selection-ratio` | `PLACEMENT_OFFICER` | Selection ratio % per company |
| `GET` | `/api/reports/students-without-applications` | `PLACEMENT_OFFICER` | Students who have not applied yet |
| `GET` | `/api/reports/top-drives` | `PLACEMENT_OFFICER` | Top 5 drives ranked by applicant count |
