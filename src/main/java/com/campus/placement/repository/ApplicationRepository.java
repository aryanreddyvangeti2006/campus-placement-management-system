package com.campus.placement.repository;

import com.campus.placement.entity.Application;
import com.campus.placement.entity.enums.ApplicationRound;
import com.campus.placement.repository.projection.CompanySelectionReportProjection;
import com.campus.placement.repository.projection.DriveApplicationsReportProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);

    @Query("""
           SELECT a FROM Application a
           JOIN FETCH a.student s
           JOIN FETCH s.user
           JOIN FETCH a.drive d
           JOIN FETCH d.company
           WHERE a.id = :id
           """)
    Optional<Application> findByIdWithDetails(@Param("id") Long id);

    @Query("""
           SELECT a FROM Application a
           JOIN FETCH a.student s
           JOIN FETCH a.drive d
           JOIN FETCH d.company
           WHERE s.id = :studentId
           ORDER BY a.appliedAt DESC
           """)
    List<Application> findByStudentIdWithDetails(@Param("studentId") Long studentId);

    /**
     * Custom JPQL query #4: Applicant lookup per drive with student & company fetched cleanly.
     */
    @Query("""
           SELECT a FROM Application a
           JOIN FETCH a.student s
           JOIN FETCH s.user
           JOIN FETCH a.drive d
           JOIN FETCH d.company
           WHERE d.id = :driveId
           ORDER BY a.appliedAt DESC
           """)
    List<Application> findByDriveIdWithDetails(@Param("driveId") Long driveId);

    @Query("""
           SELECT a FROM Application a
           JOIN FETCH a.student s
           JOIN FETCH s.user
           JOIN FETCH a.drive d
           JOIN FETCH d.company
           WHERE d.id = :driveId AND a.currentRound = :round
           ORDER BY s.ugPercentage DESC
           """)
    List<Application> findByDriveIdAndRoundWithDetails(
            @Param("driveId") Long driveId,
            @Param("round") ApplicationRound round
    );

    /**
     * SQL-driven Report 1: Applications per drive (ANSI SQL using LEFT JOIN + aggregates).
     */
    @Query(value = """
            SELECT d.id AS driveId,
                   c.name AS companyName,
                   d.job_role AS jobRole,
                   d.package_lpa AS packageLpa,
                   d.status AS driveStatus,
                   COUNT(a.id) AS totalApplicants,
                   SUM(CASE WHEN a.current_round IN ('APTITUDE', 'TECHNICAL', 'INTERVIEW') THEN 1 ELSE 0 END) AS shortlistedCount,
                   SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) AS selectedCount,
                   SUM(CASE WHEN a.current_round = 'REJECTED' THEN 1 ELSE 0 END) AS rejectedCount
            FROM drives d
            INNER JOIN companies c ON d.company_id = c.id
            LEFT JOIN applications a ON d.id = a.drive_id
            GROUP BY d.id, c.name, d.job_role, d.package_lpa, d.status
            ORDER BY totalApplicants DESC, d.id ASC
            """, nativeQuery = true)
    List<DriveApplicationsReportProjection> fetchApplicationsPerDriveReport();

    /**
     * SQL-driven Report 2: Selection ratio per company (ANSI SQL).
     */
    @Query(value = """
            SELECT c.id AS companyId,
                   c.name AS companyName,
                   c.industry AS industry,
                   COUNT(DISTINCT d.id) AS totalDrives,
                   COUNT(a.id) AS totalApplicants,
                   SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) AS totalSelected,
                   COALESCE(
                       ROUND(
                           SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) * 100.0
                           / NULLIF(COUNT(a.id), 0),
                       2),
                       0.00
                   ) AS selectionRatioPct
            FROM companies c
            LEFT JOIN drives d ON c.id = d.company_id
            LEFT JOIN applications a ON d.id = a.drive_id
            GROUP BY c.id, c.name, c.industry
            ORDER BY selectionRatioPct DESC, totalSelected DESC, c.name ASC
            """, nativeQuery = true)
    List<CompanySelectionReportProjection> fetchSelectionRatioPerCompanyReport();

    /**
     * SQL-driven Report 4: Top 5 drives by applicants.
     */
    @Query(value = """
            SELECT d.id AS driveId,
                   c.name AS companyName,
                   d.job_role AS jobRole,
                   d.package_lpa AS packageLpa,
                   d.status AS driveStatus,
                   COUNT(a.id) AS totalApplicants,
                   SUM(CASE WHEN a.current_round IN ('APTITUDE', 'TECHNICAL', 'INTERVIEW') THEN 1 ELSE 0 END) AS shortlistedCount,
                   SUM(CASE WHEN a.current_round = 'SELECTED' THEN 1 ELSE 0 END) AS selectedCount,
                   SUM(CASE WHEN a.current_round = 'REJECTED' THEN 1 ELSE 0 END) AS rejectedCount
            FROM drives d
            INNER JOIN companies c ON d.company_id = c.id
            LEFT JOIN applications a ON d.id = a.drive_id
            GROUP BY d.id, c.name, d.job_role, d.package_lpa, d.status
            HAVING COUNT(a.id) > 0
            ORDER BY totalApplicants DESC, d.package_lpa DESC
            LIMIT 5
            """, nativeQuery = true)
    List<DriveApplicationsReportProjection> fetchTop5DrivesByApplicants();
}
