package com.example.user_management.service;

import com.example.user_management.entities.Community;
import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.entities.Membership;
import com.example.user_management.exception.CommunityNotEmptyException;
import com.example.user_management.repository.MembershipRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import com.example.user_management.entities.Post;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.exception.CommunityNotEmptyException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CommunityIntegrationTest {

    @Autowired
    private CommunityService communityService;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PostRepository postRepository;

    @Test
    void deleteCommunity_shouldDeleteEmptyCommunity() {

        // ARRANGE
        Community community = new Community();

        community.setName("CommunityTest");
        community.setDescription("Community per test");
        community.setCreatedAt(LocalDateTime.now());

        Community saved =
                communityRepository.saveAndFlush(community);

        Long communityId = saved.getId();

        assertTrue(
                communityRepository.existsById(communityId)
        );

        // ACT
        boolean deleted =
                communityService.deleteCommunity(communityId);

        communityRepository.flush();

        // ASSERT
        assertTrue(deleted);

        assertFalse(
                communityRepository.existsById(communityId)
        );
    }

    @Test
    void deleteCommunity_shouldFail_whenMembersExist() {

        // ARRANGE: creiamo una community
        Community community = new Community();
        community.setName("CommunityConIscritti");
        community.setDescription("Community per test");
        community.setCreatedAt(LocalDateTime.now());

        Community savedCommunity =
                communityRepository.saveAndFlush(community);

        Long communityId = savedCommunity.getId();

        // Creiamo un'iscrizione
        Membership membership = new Membership();
        membership.setUserId(1L);
        membership.setCommunityId(communityId);
        membership.setRole("MEMBER");
        membership.setJoinedAt(LocalDateTime.now());

        membershipRepository.saveAndFlush(membership);

        // ACT + ASSERT
        CommunityNotEmptyException exception = assertThrows(
                CommunityNotEmptyException.class,
                () -> communityService.deleteCommunity(communityId)
        );

        assertEquals(
                "Impossibile eliminare una community con iscritti",
                exception.getMessage()
        );

        // La community deve esistere ancora
        assertTrue(
                communityRepository.existsById(communityId)
        );

        // L'iscrizione deve esistere ancora
        assertTrue(
                membershipRepository.existsByUserIdAndCommunityId(
                        1L, communityId
                )
        );
    }

    @Test
    void deleteCommunity_shouldFail_whenPostsExist() {

        // ARRANGE: creiamo una community
        Community community = new Community();

        community.setName("CommunityConPost");
        community.setDescription("Community per test integrazione");
        community.setCreatedAt(LocalDateTime.now());

        Community savedCommunity =
                communityRepository.saveAndFlush(community);

        Long communityId = savedCommunity.getId();

        // Creiamo un post associato alla community
        Post post = new Post();

        post.setUserId(1L);
        post.setCommunityId(communityId);
        post.setTitle("Primo post Java");
        post.setContent("Questo è un post di prova");
        post.setCreatedAt(LocalDateTime.now());

        Post savedPost = postRepository.saveAndFlush(post);

        // Verifichiamo che il post sia stato salvato
        assertNotNull(savedPost.getId());

        assertTrue(
                postRepository.existsByCommunityId(communityId)
        );

        // ACT + ASSERT: tentiamo di eliminare la community
        CommunityNotEmptyException exception = assertThrows(
                CommunityNotEmptyException.class,
                () -> communityService.deleteCommunity(communityId)
        );

        assertEquals(
                "Impossibile eliminare una community con post",
                exception.getMessage()
        );

        // La community deve esistere ancora
        assertTrue(
                communityRepository.existsById(communityId)
        );

        // Anche il post deve esistere ancora
        assertTrue(
                postRepository.existsById(savedPost.getId())
        );
    }
}