package com.example.user_management.controller;

import com.example.user_management.entities.Community;
import com.example.user_management.service.CommunityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.user_management.model.UpdateCommunityRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.example.user_management.exception.CommunityNotEmptyException;
import com.example.user_management.exception.GlobalExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @GetMapping("/communities")
    public List<Community> getAllCommunities() {
        return communityService.getAllCommunities();
    }

    @PostMapping("/communities")
    public ResponseEntity<Community> createCommunity(
            @RequestBody Community community) {

        Community savedCommunity =
                communityService.createCommunity(community);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCommunity);
    }

    @GetMapping("/communities/{communityId}")
    public ResponseEntity<Community> getCommunityById(
            @PathVariable Long communityId) {

        Community community =
                communityService.getCommunityById(communityId);

        if (community == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(community);
    }

    @PutMapping("/communities/{communityId}")
    public ResponseEntity<Community> updateCommunity(
            @PathVariable Long communityId,
            @Valid @RequestBody UpdateCommunityRequest request) {

        Community updatedCommunity =
                communityService.updateCommunity(
                        communityId,
                        request.getDescription()
                );

        if (updatedCommunity == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedCommunity);
    }

    @DeleteMapping("/communities/{communityId}")
    public ResponseEntity<Void> deleteCommunity(
            @PathVariable Long communityId) {

        boolean deleted =
                communityService.deleteCommunity(communityId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}