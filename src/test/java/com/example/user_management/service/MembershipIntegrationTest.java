package com.example.user_management.service;

import com.example.user_management.entities.Community;
import com.example.user_management.entities.Membership;
import com.example.user_management.entities.User;

import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.UserRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MembershipIntegrationTest {

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Test
    void joinAndLeaveCommunity_shouldPersistAndRemoveMembership() {

        // ARRANGE: creiamo un utente
        User user = new User();
        user.setUsername("integration_user");
        user.setName("Luca");
        user.setSurname("Test");
        user.setEmail("integration@example.com");
        user.setPassword("hash-di-test");
        user.setCreatedAt(LocalDateTime.now());

        user = userRepository.saveAndFlush(user);

        // Creiamo una community
        Community community = new Community();
        community.setName("IntegrationTestCommunity");
        community.setDescription("Community per test integrazione");
        community.setCreatedAt(LocalDateTime.now());

        community = communityRepository.saveAndFlush(community);

        Long userId = user.getId();
        Long communityId = community.getId();

        // ACT 1: iscrizione
        Membership membership =
                membershipService.joinCommunity(userId, communityId);

        // ASSERT 1: iscrizione presente
        assertNotNull(membership);
        assertEquals("MEMBER", membership.getRole());

        assertTrue(
                membershipRepository.existsByUserIdAndCommunityId(
                        userId, communityId
                )
        );

        // ACT 2: abbandono
        boolean deleted =
                membershipService.leaveCommunity(userId, communityId);

        // ASSERT 2: iscrizione eliminata
        assertTrue(deleted);

        assertFalse(
                membershipRepository.existsByUserIdAndCommunityId(
                        userId, communityId
                )
        );
    }
}