package com.gym.service;

import com.gym.model.ExpiryAlert;
import com.gym.model.Member;
import com.gym.model.Subscription;
import com.gym.repository.ExpiryAlertRepository;
import com.gym.repository.MemberRepository;
import com.gym.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpiryAlertService {

    private final SubscriptionRepository subscriptionRepository;
    private final MemberRepository memberRepository;
    private final ExpiryAlertRepository alertRepository;
    private final JavaMailSender mailSender;

    // Runs every day at 8:00 AM
    @Scheduled(cron = "0 0 8 * * *")
    public void checkAndSendExpiryAlerts() {
        LocalDate today = LocalDate.now();

        checkAlerts(today, 7, ExpiryAlert.AlertType.SEVEN_DAYS_BEFORE);
        checkAlerts(today, 3, ExpiryAlert.AlertType.THREE_DAYS_BEFORE);
        checkAlerts(today, 1, ExpiryAlert.AlertType.ONE_DAY_BEFORE);
        checkExpiredToday(today);
    }

    private void checkAlerts(LocalDate today, int daysAhead, ExpiryAlert.AlertType alertType) {
        LocalDate targetDate = today.plusDays(daysAhead);
        List<Subscription> subscriptions = subscriptionRepository.findSubscriptionsExpiringBetween(targetDate, targetDate);

        for (Subscription sub : subscriptions) {
            if (!alertRepository.existsBySubscriptionIdAndAlertType(sub.getId(), alertType)) {
                sendAlert(sub, alertType, daysAhead + " days");
            }
        }
    }

    private void checkExpiredToday(LocalDate today) {
        List<Subscription> expired = subscriptionRepository.findExpiredActiveSubscriptions(today);

        for (Subscription sub : expired) {
            // Mark subscription and member as expired
            sub.setStatus(Subscription.SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(sub);

            Member member = sub.getMember();
            member.setStatus(Member.MemberStatus.EXPIRED);
            memberRepository.save(member);

            if (!alertRepository.existsBySubscriptionIdAndAlertType(sub.getId(), ExpiryAlert.AlertType.EXPIRED_TODAY)) {
                sendAlert(sub, ExpiryAlert.AlertType.EXPIRED_TODAY, "today");
            }
        }
    }

    private void sendAlert(Subscription sub, ExpiryAlert.AlertType alertType, String when) {
        Member member = sub.getMember();
        String subject = "⚠️ Gym Membership Expiry Alert - " + member.getName();
        String message = buildMessage(member, sub, when);

        // Log alert (email sending requires SMTP config)
        System.out.println("📧 Sending alert to: " + member.getEmail());
        System.out.println("Subject: " + subject);
        System.out.println("Message: " + message);

        // Save alert record
        ExpiryAlert alert = new ExpiryAlert();
        alert.setMember(member);
        alert.setSubscription(sub);
        alert.setAlertType(alertType);
        alert.setMessage(message);
        alert.setAlertSentAt(LocalDateTime.now());

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(member.getEmail());
            mail.setSubject(subject);
            mail.setText(message);
            mailSender.send(mail);
            alert.setDelivered(true);
        } catch (Exception e) {
            System.err.println("❌ Email send failed (check SMTP config): " + e.getMessage());
            alert.setDelivered(false);
        }

        alertRepository.save(alert);
    }

    private String buildMessage(Member member, Subscription sub, String when) {
        return String.format(
                "Dear %s,\n\n" +
                "This is a reminder that your gym membership is expiring %s.\n\n" +
                "Plan: %s\n" +
                "Expiry Date: %s\n\n" +
                "Please visit the gym or contact us to renew your membership and continue enjoying our facilities.\n\n" +
                "Best Regards,\nGym Membership Portal Team",
                member.getName(),
                when,
                sub.getPlan().getName(),
                sub.getEndDate()
        );
    }

    // Manually trigger alerts (useful for testing)
    public void triggerAlertsNow() {
        checkAndSendExpiryAlerts();
    }

    public List<ExpiryAlert> getAlertsByMember(Long memberId) {
        return alertRepository.findByMemberId(memberId);
    }

    public List<ExpiryAlert> getAllAlerts() {
        return alertRepository.findAll();
    }
}
