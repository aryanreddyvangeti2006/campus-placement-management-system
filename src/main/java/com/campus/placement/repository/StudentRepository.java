package com.campus.placement.repository;

import com.campus.placement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s FROM Student s JOIN FETCH s.user WHERE s.user.id = :userId")
    Optional<Student> findByUserId(@Param("userId") Long userId);

    @Query("SELECT s FROM Student s JOIN FETCH s.user WHERE s.id = :id")
    Optional<Student> findByIdWithUser(@Param("id") Long id);

    Optional<Student> findByRollNumber(String rollNumber);

    boolean existsByRollNumber(String rollNumber);

    /**
     * Custom JPQL query #1: Find all students meeting a drive's minimum academic criteria.
     */
    @Query("""
           SELECT s FROM Student s
           JOIN FETCH s.user u
           WHERE s.tenthPercentage >= :minTenth
             AND s.twelfthPercentage >= :minTwelfth
             AND s.ugPercentage >= :minUg
             AND s.activeBacklogs <= :maxBacklogs
           ORDER BY s.ugPercentage DESC, s.fullName ASC
           """)
    List<Student> findEligibleStudents(
            @Param("minTenth") BigDecimal minTenth,
            @Param("minTwelfth") BigDecimal minTwelfth,
            @Param("minUg") BigDecimal minUg,
            @Param("maxBacklogs") Integer maxBacklogs
    );

    /**
     * Custom JPQL query #2: Find students who have not applied to any drive yet (LEFT JOIN).
     */
    @Query("""
           SELECT s FROM Student s
           JOIN FETCH s.user u
           LEFT JOIN s.applications a
           WHERE a.id IS NULL
           ORDER BY s.rollNumber ASC
           """)
    List<Student> findStudentsWithNoApplications();
}
