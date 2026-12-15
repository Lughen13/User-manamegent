package com.example.user_management.service;

import com.example.user_management.entities.Comment;
import com.example.user_management.entities.CommentVote;
import com.example.user_management.entities.User;

import com.example.user_management.repository.CommentRepository;
import com.example.user_management.repository.CommentVoteRepository;
import com.example.user_management.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CommentVoteIntegrationTest {

    @Autowired
    private CommentVoteService commentVoteService;

    @Autowired
    private CommentVoteRepository commentVoteRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void voteComment_shouldCreateUpdateAndDeleteVote() {

        // ARRANGE: creiamo un utente
        User user = new User();
        user.setUsername("comment_vote_test_user");
        user.setName("Luca");
        user.setSurname("Test");
        user.setEmail("comment.vote.test@example.com");
        user.setPassword("hash-di-test");
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.saveAndFlush(user);

        // Creiamo un commento
        Comment comment = new Comment();
        comment.setUserId(savedUser.getId());
        comment.setPostId(5L);
        comment.setContent("Commento da votare");
        comment.setCreatedAt(LocalDateTime.now());

        Comment savedComment =
                commentRepository.saveAndFlush(comment);

        Long userId = savedUser.getId();
        Long commentId = savedComment.getId();

        // ACT 1: upvote
        CommentVote upvote = commentVoteService.saveVote(
                userId, commentId, (short) 1
        );

        commentVoteRepository.flush();

        assertNotNull(upvote.getId());
        assertEquals(1, commentVoteService.getScore(commentId));

        // ACT 2: modifica in downvote
        CommentVote downvote = commentVoteService.saveVote(
                userId, commentId, (short) -1
        );

        commentVoteRepository.flush();

        assertEquals(upvote.getId(), downvote.getId());
        assertEquals((short) -1, downvote.getValue());
        assertEquals(-1, commentVoteService.getScore(commentId));

        // ACT 3: eliminazione voto
        boolean deleted = commentVoteService.deleteVote(
                userId, commentId
        );

        commentVoteRepository.flush();

        assertTrue(deleted);

        assertFalse(
                commentVoteRepository.findByUserIdAndCommentId(
                        userId, commentId
                ).isPresent()
        );

        assertEquals(0, commentVoteService.getScore(commentId));
    }
}