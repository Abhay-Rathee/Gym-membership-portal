package com.gym;

import com.gym.repository.MemberRepository;
import com.gym.repository.MembershipPlanRepository;
import com.gym.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class GymMembershipPortalApplicationTests {

    @Autowired
    private MemberService memberService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private MembershipPlanRepository planRepository;

    @Test
    void contextLoads() {
        assertThat(memberService).isNotNull();
    }

    @Test
    void plansAreSeeded() {
        assertThat(planRepository.count()).isGreaterThan(0);
    }

    @Test
    void membersAreSeeded() {
        assertThat(memberRepository.count()).isGreaterThan(0);
    }
}
