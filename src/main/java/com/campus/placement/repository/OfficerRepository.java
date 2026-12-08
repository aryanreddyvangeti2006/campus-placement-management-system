package com.campus.placement.repository;

import com.campus.placement.entity.Officer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OfficerRepository extends JpaRepository<Officer, Long> {

    @Query("SELECT o FROM Officer o JOIN FETCH o.user WHERE o.user.id = :userId")
    Optional<Officer> findByUserId(@Param("userId") Long userId);

    Optional<Officer> findByEmployeeId(String employeeId);
}
