package com.gym.controller;

import com.gym.model.Member;
import com.gym.model.Subscription;
import com.gym.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // POST /api/members - Register new member
    @PostMapping
    public ResponseEntity<Member> registerMember(@Valid @RequestBody Member member) {
        return ResponseEntity.ok(memberService.registerMember(member));
    }

    // GET /api/members - Get all members
    @GetMapping
    public ResponseEntity<List<Member>> getAllMembers() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    // GET /api/members/{id} - Get member by ID
    @GetMapping("/{id}")
    public ResponseEntity<Member> getMemberById(@PathVariable Long id) {
        return memberService.getMemberById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // PUT /api/members/{id} - Update member
    @PutMapping("/{id}")
    public ResponseEntity<Member> updateMember(@PathVariable Long id, @Valid @RequestBody Member member) {
        return ResponseEntity.ok(memberService.updateMember(id, member));
    }

    // DELETE /api/members/{id} - Delete member
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/members/{memberId}/assign-plan/{planId} - Assign plan
    @PostMapping("/{memberId}/assign-plan/{planId}")
    public ResponseEntity<Subscription> assignPlan(@PathVariable Long memberId, @PathVariable Long planId) {
        return ResponseEntity.ok(memberService.assignPlanToMember(memberId, planId));
    }

    // POST /api/members/{memberId}/renew - Renew subscription
    @PostMapping("/{memberId}/renew")
    public ResponseEntity<Subscription> renewSubscription(@PathVariable Long memberId) {
        return ResponseEntity.ok(memberService.renewSubscription(memberId));
    }

    // GET /api/members/expiring?days=7 - Get members expiring soon
    @GetMapping("/expiring")
    public ResponseEntity<List<Member>> getExpiringMembers(@RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(memberService.getExpiringMembers(days));
    }

    // GET /api/members/expired - Get expired members
    @GetMapping("/expired")
    public ResponseEntity<List<Member>> getExpiredMembers() {
        return ResponseEntity.ok(memberService.getExpiredMembers());
    }

    // GET /api/members/status/{status} - Filter by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Member>> getMembersByStatus(@PathVariable Member.MemberStatus status) {
        return ResponseEntity.ok(memberService.getMembersByStatus(status));
    }
}
