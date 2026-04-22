package com.gym.util;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;
import com.gym.model.Subscription;
import com.gym.repository.MemberRepository;
import com.gym.repository.MembershipPlanRepository;
import com.gym.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MembershipPlanRepository planRepository;
    private final MemberRepository memberRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Override
    public void run(String... args) {
        // Seed Plans
        if (planRepository.count() == 0) {
            MembershipPlan monthly = new MembershipPlan(null, "Basic Monthly", "Access to gym floor", 999.0, 30, false, false, false, MembershipPlan.PlanType.MONTHLY);
            MembershipPlan quarterly = new MembershipPlan(null, "Standard Quarterly", "Gym + Group Classes", 2499.0, 90, false, false, true, MembershipPlan.PlanType.QUARTERLY);
            MembershipPlan annual = new MembershipPlan(null, "Premium Annual", "All inclusive + Personal Trainer", 7999.0, 365, true, true, true, MembershipPlan.PlanType.ANNUAL);

            planRepository.save(monthly);
            planRepository.save(quarterly);
            planRepository.save(annual);

            System.out.println("✅ Sample plans seeded.");
        }

        // Seed Members
        if (memberRepository.count() == 0) {
            MembershipPlan plan = planRepository.findByName("Basic Monthly").orElse(null);

            Member m1 = new Member();
            m1.setName("Rahul Sharma");
            m1.setEmail("rahul@example.com");
            m1.setPhone("9876543210");
            m1.setStatus(Member.MemberStatus.ACTIVE);
            m1.setJoinDate(LocalDate.now().minusDays(25));
            m1.setPlan(plan);
            m1.setSubscriptionStartDate(LocalDate.now().minusDays(25));
            m1.setSubscriptionEndDate(LocalDate.now().plusDays(5)); // Expiring in 5 days
            memberRepository.save(m1);

            Member m2 = new Member();
            m2.setName("Priya Patel");
            m2.setEmail("priya@example.com");
            m2.setPhone("9123456789");
            m2.setStatus(Member.MemberStatus.ACTIVE);
            m2.setJoinDate(LocalDate.now().minusDays(85));
            m2.setPlan(planRepository.findByName("Standard Quarterly").orElse(null));
            m2.setSubscriptionStartDate(LocalDate.now().minusDays(85));
            m2.setSubscriptionEndDate(LocalDate.now().plusDays(2)); // Expiring in 2 days
            memberRepository.save(m2);

            // Create subscriptions
            Subscription s1 = new Subscription(null, m1, plan, m1.getSubscriptionStartDate(), m1.getSubscriptionEndDate(), Subscription.SubscriptionStatus.ACTIVE, 999.0, null, "Initial subscription");
            subscriptionRepository.save(s1);

            System.out.println("✅ Sample members seeded.");
        }
    }
}
