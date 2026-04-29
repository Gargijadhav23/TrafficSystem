package com.traffic.service;

import com.traffic.entity.Violation;
import com.traffic.repository.ViolationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Business logic lives here.
 * Controller calls Service → Service calls Repository.
 */
@Service
public class ViolationService {

    @Autowired
    private ViolationRepository repo;

    /**
     * Calculate fine, set it on the entity, then save to DB.
     */
    public Violation addViolation(Violation violation) {
        int fine = calculateFine(violation.getSpeed());
        violation.setFine(fine);
        return repo.save(violation);
    }

    /**
     * Aggregate stats for the dashboard.
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalViolations",    repo.count());
        stats.put("totalFineCollected", repo.sumAllFines());
        stats.put("highestSpeed",       repo.maxSpeed());
        return stats;
    }

    // ─── Fine Logic ──────────────────────────────────────────────────────────
    private int calculateFine(int speed) {
        if (speed > 100) return 2000;
        if (speed > 80)  return 1000;
        if (speed > 60)  return 500;
        return 0;
    }
}
