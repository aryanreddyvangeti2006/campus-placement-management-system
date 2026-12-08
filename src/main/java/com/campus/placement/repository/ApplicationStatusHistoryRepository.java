package com.campus.placement.repository;

import com.campus.placement.entity.ApplicationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistory, Long> {

    @Query("""
           SELECT h FROM ApplicationStatusHistory h
           LEFT JOIN FETCH h.changedByOfficer
           WHERE h.application.id = :applicationId
           ORDER BY h.changedAt ASC, h.id ASC
           """)
    List<ApplicationStatusHistory> findByApplicationIdOrderByChangedAtAsc(@Param("applicationId") Long applicationId);
}
