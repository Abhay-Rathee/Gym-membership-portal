package com.gym.controller;

import com.gym.model.MembershipPlan;
import com.gym.service.MembershipPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class MembershipPlanController {

    private final MembershipPlanService planService;

    // POST /api/plans - Create plan
    @PostMapping
    public ResponseEntity<MembershipPlan> createPlan(@Valid @RequestBody MembershipPlan plan) {
        return ResponseEntity.ok(planService.createPlan(plan));
    }

    // GET /api/plans - Get all plans
    @GetMapping
    public ResponseEntity<List<MembershipPlan>> getAllPlans() {
        return ResponseEntity.ok(planService.getAllPlans());
    }

    // GET /api/plans/{id} - Get plan by ID
    @GetMapping("/{id}")
    public ResponseEntity<MembershipPlan> getPlanById(@PathVariable Long id) {
        return planService.getPlanById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT /api/plans/{id} - Update plan
    @PutMapping("/{id}")
    public ResponseEntity<MembershipPlan> updatePlan(@PathVariable Long id, @Valid @RequestBody MembershipPlan plan) {
        return ResponseEntity.ok(planService.updatePlan(id, plan));
    }

    // DELETE /api/plans/{id} - Delete plan
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        planService.deletePlan(id);
        return ResponseEntity.noContent().build();
    }
}
