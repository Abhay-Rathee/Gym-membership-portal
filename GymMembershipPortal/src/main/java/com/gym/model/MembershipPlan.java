package com.gym.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "membership_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Plan name is required")
    @Column(unique = true)
    private String name;

    private String description;

    @Positive(message = "Price must be positive")
    private double price;

    @Positive(message = "Duration must be positive")
    private int durationInDays;  // e.g., 30, 90, 180, 365

    private boolean includesPersonalTraining;

    private boolean includesPoolAccess;

    private boolean includesGroupClasses;

    @Enumerated(EnumType.STRING)
    private PlanType planType;

    public enum PlanType {
        MONTHLY, QUARTERLY, HALF_YEARLY, ANNUAL
    }
}
