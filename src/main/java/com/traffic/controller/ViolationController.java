package com.traffic.controller;

import com.traffic.entity.Violation;
import com.traffic.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller — exposes two endpoints:
 *   POST /addViolation  → record a new violation
 *   GET  /stats         → return dashboard stats
 *
 * @CrossOrigin allows the HTML frontend (file://) to call this API.
 */
@RestController
@CrossOrigin(origins = "*")   // allow all origins for local dev
public class ViolationController {

    @Autowired
    private ViolationService service;

    /**
     * POST /addViolation
     * Body: { "vehicleNumber": "MH12AB1234", "speed": 95 }
     */
    @PostMapping("/addViolation")
    public ResponseEntity<Violation> addViolation(@RequestBody Violation violation) {
        Violation saved = service.addViolation(violation);
        return ResponseEntity.ok(saved);
    }

    /**
     * GET /stats
     * Returns: { totalViolations, totalFineCollected, highestSpeed }
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(service.getStats());
    }
}
