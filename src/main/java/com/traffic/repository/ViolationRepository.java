package com.traffic.repository;

import com.traffic.entity.Violation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository — gives us free CRUD methods.
 * Custom queries use JPQL (Java Persistence Query Language).
 */
@Repository
public interface ViolationRepository extends JpaRepository<Violation, Long> {

    // Sum of all fines
    @Query("SELECT COALESCE(SUM(v.fine), 0L) FROM Violation v")
    long sumAllFines();

    // Highest speed recorded
    @Query("SELECT COALESCE(MAX(v.speed), 0) FROM Violation v")
    int maxSpeed();
}
