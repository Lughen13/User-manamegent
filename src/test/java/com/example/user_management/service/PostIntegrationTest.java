package com.example.user_management.service;

import com.example.user_management.entities.User;
import com.example.user_management.entities.Community;
import com.example.user_management.entities.Membership;
import com.example.user_management.entities.Post;

import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.PostRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PostIntegrationTest {

    @Autowired
    private PostService postService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private MembershipRepository membershipRepository;

    @Autowired
    private PostRepository postRepository;

    @Test
    void createPost_shouldPersistPost_whenUserIsMember() {

        // ARRANGE: creiamo un utente
        User user = new User();
        user.setUsername("post_test_user");
        user.setName("Luca");
        user.setSurname("Test");
        user.setEmail("post.integration@example.com");
        user.setPassword("hash-di-test");
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.saveAndFlush(user);

        // Creiamo una community
        Community community = new Community();
        community.setName("PostIntegrationCommunity");
        community.setDescription("Community per test post");
        community.setCreatedAt(LocalDateTime.now());

        Community savedCommunity =
                communityRepository.saveAndFlush(community);

        // Iscriviamo l'utente alla community
        Membership membership = new Membership();
        membership.setUserId(savedUser.getId());
        membership.setCommunityId(savedCommunity.getId());
        membership.setRole("MEMBER");
        membership.setJoinedAt(LocalDateTime.now());

        membershipRepository.saveAndFlush(membership);

        // Prepariamo il post
        Post post = new Post();
        post.setUserId(savedUser.getId());
        post.setCommunityId(savedCommunity.getId());
        post.setTitle("Il mio primo post");
        post.setContent("Sto imparando Spring Boot");

        // ACT
        Post savedPost = postService.createPost(post);

        postRepository.flush();

        // ASSERT
        assertNotNull(savedPost.getId());
        assertNotNull(savedPost.getCreatedAt());
        assertNull(savedPost.getUpdatedAt());

        Post persistedPost = postRepository
                .findById(savedPost.getId())
                .orElseThrow();

        assertEquals(
                "Il mio primo post",
                persistedPost.getTitle()
        );

        assertEquals(
                "Sto imparando Spring Boot",
                persistedPost.getContent()
        );

        assertEquals(savedUser.getId(), persistedPost.getUserId());

        assertEquals(
                savedCommunity.getId(),
                persistedPost.getCommunityId()
        );
    }

    @Test
    void deletePost_shouldRemovePost_whenUserIsAuthor() {

        // ARRANGE
        Post post = new Post();
        post.setUserId(1L);
        post.setCommunityId(5L);
        post.setTitle("Post da eliminare");
        post.setContent("Contenuto di prova");
        post.setCreatedAt(LocalDateTime.now());

        Post savedPost = postRepository.saveAndFlush(post);

        Long postId = savedPost.getId();

        assertTrue(postRepository.existsById(postId));

        // ACT
        boolean deleted = postService.deletePost(postId, 1L);

        postRepository.flush();

        // ASSERT
        assertTrue(deleted);
        assertFalse(postRepository.existsById(postId));
    }
}