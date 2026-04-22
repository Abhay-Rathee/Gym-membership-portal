package com.gym.repository;

import com.gym.model.ExpiryAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpiryAlertRepository extends JpaRepository<ExpiryAlert, Long> {

    List<ExpiryAlert> findByMemberId(Long memberId);

    List<ExpiryAlert> findByDeliveredFalse();

    boolean existsBySubscriptionIdAndAlertType(Long subscriptionId, ExpiryAlert.AlertType alertType);
}
