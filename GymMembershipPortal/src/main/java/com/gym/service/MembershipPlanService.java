package com.gym.service;

import com.gym.model.MembershipPlan;
import com.gym.repository.MembershipPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MembershipPlanService {

    private final MembershipPlanRepository planRepository;

    public MembershipPlan createPlan(MembershipPlan plan) {
        if (planRepository.findByName(plan.getName()).isPresent()) {
            throw new RuntimeException("Plan with this name already exists.");
        }
        return planRepository.save(plan);
    }

    public List<MembershipPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public Optional<MembershipPlan> getPlanById(Long id) {
        return planRepository.findById(id);
    }

    public MembershipPlan updatePlan(Long id, MembershipPlan updated) {
        return planRepository.findById(id).map(existing -> {
            existing.setName(updated.getName());
            existing.setDescription(updated.getDescription());
            existing.setPrice(updated.getPrice());
            existing.setDurationInDays(updated.getDurationInDays());
            existing.setPlanType(updated.getPlanType());
            existing.setIncludesPersonalTraining(updated.isIncludesPersonalTraining());
            existing.setIncludesPoolAccess(updated.isIncludesPoolAccess());
            existing.setIncludesGroupClasses(updated.isIncludesGroupClasses());
            return planRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Plan not found with id: " + id));
    }

    public void deletePlan(Long id) {
        planRepository.deleteById(id);
    }
}
