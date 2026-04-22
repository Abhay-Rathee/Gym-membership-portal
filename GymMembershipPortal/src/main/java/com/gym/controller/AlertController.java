package com.gym.controller;

import com.gym.model.ExpiryAlert;
import com.gym.service.ExpiryAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final ExpiryAlertService alertService;

    // GET /api/alerts - Get all alerts
    @GetMapping
    public ResponseEntity<List<ExpiryAlert>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    // GET /api/alerts/member/{memberId} - Alerts for a specific member
    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<ExpiryAlert>> getAlertsByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(alertService.getAlertsByMember(memberId));
    }

    // POST /api/alerts/trigger - Manually trigger alert check (for testing)
    @PostMapping("/trigger")
    public ResponseEntity<String> triggerAlerts() {
        alertService.triggerAlertsNow();
        return ResponseEntity.ok("✅ Alert check triggered successfully.");
    }
}
