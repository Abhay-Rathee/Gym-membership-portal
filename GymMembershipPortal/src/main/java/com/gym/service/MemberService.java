package com.gym.service;

import com.gym.model.Member;
import com.gym.model.MembershipPlan;
import com.gym.model.Subscription;
import com.gym.repository.MemberRepository;
import com.gym.repository.MembershipPlanRepository;
import com.gym.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final MembershipPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;

    // ─── MEMBER CRUD ────────────────────────────────────────────────

    public Member registerMember(Member member) {
        if (memberRepository.findByEmail(member.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered: " + member.getEmail());
        }
        member.setJoinDate(LocalDate.now());
        member.setStatus(Member.MemberStatus.ACTIVE);
        return memberRepository.save(member);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Optional<Member> getMemberById(Long id) {
        return memberRepository.findById(id);
    }

    public Optional<Member> getMemberByEmail(String email) {
        return memberRepository.findByEmail(email);
    }

    public Member updateMember(Long id, Member updatedMember) {
        return memberRepository.findById(id).map(existing -> {
            existing.setName(updatedMember.getName());
            existing.setPhone(updatedMember.getPhone());
            existing.setAddress(updatedMember.getAddress());
            return memberRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Member not found with id: " + id));
    }

    public void deleteMember(Long id) {
        memberRepository.deleteById(id);
    }

    public List<Member> getMembersByStatus(Member.MemberStatus status) {
        return memberRepository.findByStatus(status);
    }

    // ─── SUBSCRIPTION ASSIGNMENT ─────────────────────────────────────

    @Transactional
    public Subscription assignPlanToMember(Long memberId, Long planId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        MembershipPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(plan.getDurationInDays());

        // Update member subscription dates
        member.setPlan(plan);
        member.setSubscriptionStartDate(startDate);
        member.setSubscriptionEndDate(endDate);
        member.setStatus(Member.MemberStatus.ACTIVE);
        member.setAlertSent(false);
        memberRepository.save(member);

        // Create Subscription record
        Subscription subscription = new Subscription();
        subscription.setMember(member);
        subscription.setPlan(plan);
        subscription.setStartDate(startDate);
        subscription.setEndDate(endDate);
        subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);
        subscription.setAmountPaid(plan.getPrice());

        return subscriptionRepository.save(subscription);
    }

    @Transactional
    public Subscription renewSubscription(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        if (member.getPlan() == null) {
            throw new RuntimeException("No plan assigned. Assign a plan first.");
        }

        // Expire old active subscription
        subscriptionRepository
                .findTopByMemberIdAndStatusOrderByEndDateDesc(memberId, Subscription.SubscriptionStatus.ACTIVE)
                .ifPresent(old -> {
                    old.setStatus(Subscription.SubscriptionStatus.RENEWED);
                    subscriptionRepository.save(old);
                });

        MembershipPlan plan = member.getPlan();
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(plan.getDurationInDays());

        member.setSubscriptionStartDate(startDate);
        member.setSubscriptionEndDate(endDate);
        member.setStatus(Member.MemberStatus.ACTIVE);
        member.setAlertSent(false);
        memberRepository.save(member);

        Subscription subscription = new Subscription();
        subscription.setMember(member);
        subscription.setPlan(plan);
        subscription.setStartDate(startDate);
        subscription.setEndDate(endDate);
        subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);
        subscription.setAmountPaid(plan.getPrice());

        return subscriptionRepository.save(subscription);
    }

    public List<Member> getExpiringMembers(int withinDays) {
        LocalDate today = LocalDate.now();
        LocalDate target = today.plusDays(withinDays);
        return memberRepository.findMembersExpiringBetween(today, target);
    }

    public List<Member> getExpiredMembers() {
        return memberRepository.findExpiredMembers(LocalDate.now());
    }
}
