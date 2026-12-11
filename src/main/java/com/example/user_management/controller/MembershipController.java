package com.example.user_management.controller;

import com.example.user_management.model.MemberPage;
import com.example.user_management.service.MembershipService;
import com.example.user_management.entities.Membership;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @GetMapping("/communities/{communityId}/members")
    public ResponseEntity<MemberPage> getMembers(
            @PathVariable Integer communityId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {

        MemberPage response = membershipService.getMembersPage(
                communityId.longValue(),
                page,
                size
        );

        return ResponseEntity.ok(response);
    }
    @PostMapping("/communities/{communityId}/join")
    public ResponseEntity<Membership> joinCommunity(
            @PathVariable Long communityId,
            @RequestBody Map<String, Long> request) {

        Long userId = request.get("userId");
        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        Membership membership =
                membershipService.joinCommunity(userId, communityId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(membership);
    }

    @DeleteMapping("/communities/{communityId}/leave")
    public ResponseEntity<Void> leaveCommunity(
            @PathVariable Long communityId,
            @RequestParam Long userId) {

        if (userId == null || userId <= 0 || communityId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        boolean deleted =
                membershipService.leaveCommunity(userId, communityId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}