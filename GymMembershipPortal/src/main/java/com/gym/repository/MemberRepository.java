package com.gym.repository;

import com.gym.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmail(String email);

    List<Member> findByStatus(Member.MemberStatus status);

    // Members whose subscription expires within given days
    @Query("SELECT m FROM Member m WHERE m.subscriptionEndDate BETWEEN :today AND :targetDate AND m.status = 'ACTIVE'")
    List<Member> findMembersExpiringBetween(LocalDate today, LocalDate targetDate);

    // Members whose subscription has already expired
    @Query("SELECT m FROM Member m WHERE m.subscriptionEndDate < :today AND m.status = 'ACTIVE'")
    List<Member> findExpiredMembers(LocalDate today);

    List<Member> findByAlertSentFalseAndSubscriptionEndDateBetween(LocalDate start, LocalDate end);
}
