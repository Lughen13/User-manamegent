package com.example.user_management.service;

import com.example.user_management.entities.User;
import com.example.user_management.entities.Post;
import com.example.user_management.entities.Community;
import com.example.user_management.entities.PostVote;

import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.repository.PostVoteRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PostVoteIntegrationTest {

    @Autowired
    private PostVoteService postVoteService;

    @Autowired
    private PostVoteRepository postVoteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Test
    void votePost_shouldCreateUpdateAndRemoveVote() {

        // ARRANGE: creiamo un utente
        User user = new User();
        user.setUsername("vote_integration_user");
        user.setName("Luca");
        user.setSurname("Test");
        user.setEmail("vote.integration@example.com");
        user.setPassword("hash-di-test");
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.saveAndFlush(user);

        // Creiamo una community
        Community community = new Community();
        community.setName("VoteIntegrationCommunity");
        community.setDescription("Community per test voti");
        community.setCreatedAt(LocalDateTime.now());

        Community savedCommunity =
                communityRepository.saveAndFlush(community);

        // Creiamo un post
        Post post = new Post();
        post.setUserId(savedUser.getId());
        post.setCommunityId(savedCommunity.getId());
        post.setTitle("Post da votare");
        post.setContent("Contenuto di prova");
        post.setCreatedAt(LocalDateTime.now());

        Post savedPost = postRepository.saveAndFlush(post);

        Long userId = savedUser.getId();
        Long postId = savedPost.getId();

        // ACT 1: creiamo un upvote
        PostVote upvote =
                postVoteService.votePost(userId, postId, (short) 1);

        postVoteRepository.flush();

        // ASSERT 1
        assertNotNull(upvote.getId());
        assertEquals((short) 1, upvote.getValue());
        assertEquals(1L, postVoteService.getPostScore(postId));

        // ACT 2: modifichiamo il voto
        PostVote downvote =
                postVoteService.votePost(userId, postId, (short) -1);

        postVoteRepository.flush();

        // ASSERT 2
        assertEquals(upvote.getId(), downvote.getId());
        assertEquals((short) -1, downvote.getValue());
        assertEquals(-1L, postVoteService.getPostScore(postId));

        // ACT 3: eliminiamo il voto
        boolean removed =
                postVoteService.removeVote(userId, postId);

        postVoteRepository.flush();

        // ASSERT 3
        assertTrue(removed);

        assertFalse(
                postVoteRepository.existsByUserIdAndPostId(
                        userId, postId
                )
        );

        assertEquals(0L, postVoteService.getPostScore(postId));
    }
}