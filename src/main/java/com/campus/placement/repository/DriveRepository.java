package com.campus.placement.repository;

import com.campus.placement.entity.Drive;
import com.campus.placement.entity.enums.DriveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DriveRepository extends JpaRepository<Drive, Long> {

    @Query("""
           SELECT d FROM Drive d
           JOIN FETCH d.company
           JOIN FETCH d.createdByOfficer
           ORDER BY d.applicationDeadline ASC, d.id DESC
           """)
    List<Drive> findAllWithDetails();

    @Query("""
           SELECT d FROM Drive d
           JOIN FETCH d.company
           JOIN FETCH d.createdByOfficer
           WHERE d.status = :status
           ORDER BY d.applicationDeadline ASC
           """)
    List<Drive> findByStatusWithDetails(@Param("status") DriveStatus status);

    @Query("""
           SELECT d FROM Drive d
           JOIN FETCH d.company
           JOIN FETCH d.createdByOfficer
           WHERE d.id = :id
           """)
    Optional<Drive> findByIdWithDetails(@Param("id") Long id);

    /**
     * Custom JPQL query #3: Find OPEN drives before deadline where a student meets all cutoffs.
     */
    @Query("""
           SELECT d FROM Drive d
           JOIN FETCH d.company
           JOIN FETCH d.createdByOfficer
           WHERE d.status = com.campus.placement.entity.enums.DriveStatus.OPEN
             AND d.applicationDeadline >= :today
             AND :tenth >= d.minTenthPct
             AND :twelfth >= d.minTwelfthPct
             AND :ug >= d.minUgPct
             AND :backlogs <= d.maxAllowedBacklogs
           ORDER BY d.packageLpa DESC, d.applicationDeadline ASC
           """)
    List<Drive> findEligibleOpenDrives(
            @Param("today") LocalDate today,
            @Param("tenth") BigDecimal tenth,
            @Param("twelfth") BigDecimal twelfth,
            @Param("ug") BigDecimal ug,
            @Param("backlogs") Integer backlogs
    );
}
