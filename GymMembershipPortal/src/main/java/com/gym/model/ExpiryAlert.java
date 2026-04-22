package com.gym.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "expiry_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpiryAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    private LocalDateTime alertSentAt;

    @Enumerated(EnumType.STRING)
    private AlertType alertType;

    private String message;

    private boolean delivered = false;

    public enum AlertType {
        SEVEN_DAYS_BEFORE,
        THREE_DAYS_BEFORE,
        ONE_DAY_BEFORE,
        EXPIRED_TODAY
    }
}
