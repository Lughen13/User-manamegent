package com.example.user_management.service;

import com.example.user_management.entities.Comment;
import com.example.user_management.entities.Post;
import com.example.user_management.entities.User;
import com.example.user_management.entities.Community;
import com.example.user_management.entities.CommentVote;
import com.example.user_management.repository.CommentVoteRepository;
import com.example.user_management.exception.CommentNotEmptyException;
import com.example.user_management.exception.CommentForbiddenException;
import com.example.user_management.repository.CommentRepository;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class CommentIntegrationTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommunityRepository communityRepository;

    @Autowired
    private CommentVoteRepository commentVoteRepository;

    @Test
    void createComment_shouldPersistAndRetrieveComment() {

        // ARRANGE: creiamo un utente
        User user = new User();
        user.setUsername("comment_integration_user");
        user.setName("Luca");
        user.setSurname("Test");
        user.setEmail("comment.integration@example.com");
        user.setPassword("hash-di-test");
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userRepository.saveAndFlush(user);

        // Creiamo una community
        Community community = new Community();
        community.setName("CommentIntegrationCommunity");
        community.setDescription("Community per test commenti");
        community.setCreatedAt(LocalDateTime.now());

        Community savedCommunity =
                communityRepository.saveAndFlush(community);

        // Creiamo un post
        Post post = new Post();
        post.setUserId(savedUser.getId());
        post.setCommunityId(savedCommunity.getId());
        post.setTitle("Post per test commenti");
        post.setContent("Contenuto del post");
        post.setCreatedAt(LocalDateTime.now());

        Post savedPost = postRepository.saveAndFlush(post);

        // Prepariamo il commento
        Comment comment = new Comment();
        comment.setUserId(savedUser.getId());
        comment.setContent("Il mio primo commento");

        // ACT
        Comment savedComment = commentService.createComment(
                savedPost.getId(),
                comment
        );

        commentRepository.flush();

        // ASSERT
        assertNotNull(savedComment.getId());
        assertNotNull(savedComment.getCreatedAt());
        assertNull(savedComment.getUpdatedAt());

        assertTrue(
                commentRepository.existsById(savedComment.getId())
        );

        List<Comment> comments =
                commentService.getCommentsByPostId(savedPost.getId());

        assertEquals(1, comments.size());
        assertEquals(
                "Il mio primo commento",
                comments.get(0).getContent()
        );

        assertEquals(
                savedUser.getId(),
                comments.get(0).getUserId()
        );

        assertEquals(
                savedPost.getId(),
                comments.get(0).getPostId()
        );
    }
    @Test
    void updateComment_shouldPersistChanges_whenUserIsAuthor() {

        // ARRANGE: creiamo un commento
        Comment comment = new Comment();

        comment.setUserId(10L);
        comment.setPostId(5L);
        comment.setContent("Contenuto originale");
        comment.setCreatedAt(
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );

        Comment savedComment =
                commentRepository.saveAndFlush(comment);

        Long commentId = savedComment.getId();
        LocalDateTime createdAt = savedComment.getCreatedAt();

        // Prepariamo la modifica
        Comment updatedData = new Comment();
        updatedData.setContent("Contenuto aggiornato");

        // ACT
        Comment updatedComment = commentService.updateComment(
                commentId,
                10L,
                updatedData
        );

        commentRepository.flush();

        // Rileggiamo dal database
        Comment persistedComment = commentRepository
                .findById(commentId)
                .orElseThrow();

        // ASSERT
        assertNotNull(updatedComment);

        assertEquals(
                "Contenuto aggiornato",
                persistedComment.getContent()
        );

        assertEquals(10L, persistedComment.getUserId());
        assertEquals(5L, persistedComment.getPostId());

        assertEquals(
                createdAt,
                persistedComment.getCreatedAt()
        );

        assertNotNull(persistedComment.getUpdatedAt());
    }

    @Test
    void deleteComment_shouldRemoveComment_whenUserIsAuthor() {

        // ARRANGE
        Long userId = 10L;

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setPostId(5L);
        comment.setContent("Commento da eliminare");
        comment.setCreatedAt(LocalDateTime.now());

        Comment savedComment =
                commentRepository.saveAndFlush(comment);

        Long commentId = savedComment.getId();

        // Verifichiamo che esista
        assertTrue(commentRepository.existsById(commentId));

        // ACT
        boolean deleted = commentService.deleteComment(
                commentId,
                userId
        );

        commentRepository.flush();

        // ASSERT
        assertTrue(deleted);

        assertFalse(
                commentRepository.existsById(commentId)
        );
    }

    @Test
    void deleteComment_shouldFail_whenUserIsNotAuthor() {

        // ARRANGE
        Long authorId = 10L;
        Long otherUserId = 20L;

        Comment comment = new Comment();
        comment.setUserId(authorId);
        comment.setPostId(5L);
        comment.setContent("Commento originale");
        comment.setCreatedAt(LocalDateTime.now());

        Comment savedComment =
                commentRepository.saveAndFlush(comment);

        Long commentId = savedComment.getId();

        // ACT + ASSERT
        CommentForbiddenException exception = assertThrows(
                CommentForbiddenException.class,
                () -> commentService.deleteComment(
                        commentId,
                        otherUserId
                )
        );

        assertEquals(
                "Non sei autorizzato a eliminare questo commento",
                exception.getMessage()
        );

        // Il commento deve esistere ancora
        assertTrue(commentRepository.existsById(commentId));

        // Il contenuto deve essere invariato
        Comment persistedComment =
                commentRepository.findById(commentId).orElseThrow();

        assertEquals(
                "Commento originale",
                persistedComment.getContent()
        );

        assertEquals(authorId, persistedComment.getUserId());
    }

    @Test
    void deleteComment_shouldFail_whenVotesExist() {

        // ARRANGE: creiamo un commento
        Long authorId = 10L;

        Comment comment = new Comment();
        comment.setUserId(authorId);
        comment.setPostId(5L);
        comment.setContent("Commento con voti");
        comment.setCreatedAt(LocalDateTime.now());

        Comment savedComment =
                commentRepository.saveAndFlush(comment);

        Long commentId = savedComment.getId();

        // Creiamo un voto associato al commento
        CommentVote vote = new CommentVote();
        vote.setUserId(20L);
        vote.setCommentId(commentId);
        vote.setValue((short) 1);
        vote.setCreatedAt(LocalDateTime.now());

        CommentVote savedVote =
                commentVoteRepository.saveAndFlush(vote);

        // Verifichiamo che il voto sia presente
        assertTrue(
                commentVoteRepository.existsByCommentId(commentId)
        );

        // ACT + ASSERT
        CommentNotEmptyException exception = assertThrows(
                CommentNotEmptyException.class,
                () -> commentService.deleteComment(
                        commentId,
                        authorId
                )
        );

        assertEquals(
                "Impossibile eliminare un commento con voti",
                exception.getMessage()
        );

        // Il commento deve esistere ancora
        assertTrue(
                commentRepository.existsById(commentId)
        );

        // Il voto deve esistere ancora
        assertTrue(
                commentVoteRepository.existsById(savedVote.getId())
        );
    }

}