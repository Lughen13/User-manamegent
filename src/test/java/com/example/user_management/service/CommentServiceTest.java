package com.example.user_management.service;

import com.example.user_management.entities.Comment;
import com.example.user_management.repository.CommentRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import com.example.user_management.repository.PostRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.exception.CommentForbiddenException;
import java.util.Optional;
import java.time.LocalDateTime;
import com.example.user_management.repository.CommentVoteRepository;
import com.example.user_management.exception.CommentNotEmptyException;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentService commentService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private CommentVoteRepository commentVoteRepository;

    @Test
    void createComment_shouldSaveComment() {

        // ARRANGE
        Long postId = 5L;

        Comment comment = new Comment();
        comment.setUserId(1L);
        comment.setContent("Il mio primo commento");

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userRepository.existsById(1L))
                .thenReturn(true);

        when(postRepository.existsById(5L))
                .thenReturn(true);

        // ACT
        Comment result = commentService.createComment(
                postId,
                comment
        );

        // ASSERT
        assertNotNull(result);

        assertEquals(1L, result.getUserId());
        assertEquals(5L, result.getPostId());

        assertEquals(
                "Il mio primo commento",
                result.getContent()
        );

        assertNotNull(result.getCreatedAt());
        assertNull(result.getUpdatedAt());

        verify(commentRepository)
                .save(any(Comment.class));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void createComment_shouldThrowException_whenContentIsBlank(
            String content) {

        // ARRANGE
        Long postId = 5L;

        Comment comment = new Comment();
        comment.setUserId(1L);
        comment.setContent(content);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commentService.createComment(postId, comment)
        );

        assertEquals(
                "Il contenuto del commento non può essere vuoto",
                exception.getMessage()
        );

        verify(commentRepository, never())
                .save(any(Comment.class));
    }

    @Test
    void createComment_shouldThrowException_whenContentExceeds2000Characters() {

        // ARRANGE
        Long postId = 5L;

        Comment comment = new Comment();
        comment.setUserId(1L);
        comment.setContent("A".repeat(2001));

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commentService.createComment(postId, comment)
        );

        assertEquals(
                "Il contenuto del commento non può superare 2000 caratteri",
                exception.getMessage()
        );

        verify(commentRepository, never())
                .save(any(Comment.class));
    }

    @Test
    void createComment_shouldThrowException_whenUserDoesNotExist() {

        // ARRANGE
        Long postId = 5L;
        Long userId = 99L;

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setContent("Commento di prova");

        when(userRepository.existsById(userId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commentService.createComment(postId, comment)
        );

        assertEquals(
                "Utente non trovato",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);

        verify(commentRepository, never())
                .save(any(Comment.class));
    }

    @Test
    void createComment_shouldThrowException_whenPostDoesNotExist() {

        // ARRANGE
        Long postId = 99L;
        Long userId = 1L;

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setContent("Commento di prova");

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(postRepository.existsById(postId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commentService.createComment(postId, comment)
        );

        assertEquals(
                "Post non trovato",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);
        verify(postRepository).existsById(postId);

        verify(commentRepository, never())
                .save(any(Comment.class));
    }

    @Test
    void updateComment_shouldThrowException_whenUserIsNotAuthor() {

        // ARRANGE
        Long commentId = 1L;

        Comment existingComment = new Comment();
        existingComment.setId(commentId);
        existingComment.setUserId(10L);
        existingComment.setContent("Contenuto originale");

        Comment updatedComment = new Comment();
        updatedComment.setContent("Contenuto modificato");

        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(existingComment));

        // ACT + ASSERT
        CommentForbiddenException exception = assertThrows(
                CommentForbiddenException.class,
                () -> commentService.updateComment(
                        commentId,
                        20L,
                        updatedComment
                )
        );

        assertEquals(
                "Non sei autorizzato a modificare questo commento",
                exception.getMessage()
        );

        assertEquals(
                "Contenuto originale",
                existingComment.getContent()
        );

        verify(commentRepository, never())
                .save(any(Comment.class));
    }

    @Test
    void updateComment_shouldUpdateContent_whenUserIsAuthor() {

        // ARRANGE
        Long commentId = 1L;
        Long userId = 10L;

        Comment existingComment = new Comment();
        existingComment.setId(commentId);
        existingComment.setUserId(userId);
        existingComment.setPostId(5L);
        existingComment.setContent("Contenuto originale");

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        existingComment.setCreatedAt(createdAt);

        Comment updatedComment = new Comment();
        updatedComment.setContent("Contenuto aggiornato");

        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(existingComment));

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Comment result = commentService.updateComment(
                commentId,
                userId,
                updatedComment
        );

        // ASSERT
        assertNotNull(result);

        assertEquals(
                "Contenuto aggiornato",
                result.getContent()
        );

        assertEquals(userId, result.getUserId());
        assertEquals(5L, result.getPostId());
        assertEquals(createdAt, result.getCreatedAt());

        assertNotNull(result.getUpdatedAt());
        assertFalse(result.getUpdatedAt().isBefore(createdAt));

        verify(commentRepository).findById(commentId);
        verify(commentRepository).save(existingComment);
    }

    @Test
    void updateComment_shouldReturnNull_whenCommentDoesNotExist() {

        // ARRANGE
        Long commentId = 99L;
        Long userId = 10L;

        Comment updatedComment = new Comment();
        updatedComment.setContent("Nuovo contenuto");

        when(commentRepository.findById(commentId))
                .thenReturn(Optional.empty());

        // ACT
        Comment result = commentService.updateComment(
                commentId,
                userId,
                updatedComment
        );

        // ASSERT
        assertNull(result);

        verify(commentRepository).findById(commentId);

        verify(commentRepository, never())
                .save(any(Comment.class));
    }

    @Test
    void deleteComment_shouldReturnTrue_whenUserIsAuthor() {

        // ARRANGE
        Long commentId = 1L;
        Long userId = 10L;

        Comment comment = new Comment();
        comment.setId(commentId);
        comment.setUserId(userId);
        comment.setContent("Commento da eliminare");

        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(comment));

        // ACT
        boolean result = commentService.deleteComment(
                commentId,
                userId
        );

        // ASSERT
        assertTrue(result);

        verify(commentRepository).findById(commentId);
        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_shouldReturnFalse_whenCommentDoesNotExist() {

        // ARRANGE
        Long commentId = 99L;
        Long userId = 10L;

        when(commentRepository.findById(commentId))
                .thenReturn(Optional.empty());

        // ACT
        boolean result = commentService.deleteComment(
                commentId,
                userId
        );

        // ASSERT
        assertFalse(result);

        verify(commentRepository).findById(commentId);

        verify(commentRepository, never())
                .delete(any(Comment.class));
    }

    @Test
    void deleteComment_shouldThrowException_whenUserIsNotAuthor() {

        // ARRANGE
        Long commentId = 1L;

        Comment comment = new Comment();
        comment.setId(commentId);
        comment.setUserId(10L);
        comment.setContent("Commento originale");

        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(comment));

        // ACT + ASSERT
        CommentForbiddenException exception = assertThrows(
                CommentForbiddenException.class,
                () -> commentService.deleteComment(
                        commentId,
                        20L
                )
        );

        assertEquals(
                "Non sei autorizzato a eliminare questo commento",
                exception.getMessage()
        );

        verify(commentRepository).findById(commentId);

        verify(commentRepository, never())
                .delete(any(Comment.class));
    }

    @Test
    void deleteComment_shouldThrowException_whenVotesExist() {

        // ARRANGE
        Long commentId = 1L;
        Long userId = 10L;

        Comment comment = new Comment();
        comment.setId(commentId);
        comment.setUserId(userId);
        comment.setContent("Commento con voti");

        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(comment));

        when(commentVoteRepository.existsByCommentId(commentId))
                .thenReturn(true);

        // ACT + ASSERT
        CommentNotEmptyException exception = assertThrows(
                CommentNotEmptyException.class,
                () -> commentService.deleteComment(commentId, userId)
        );

        assertEquals(
                "Impossibile eliminare un commento con voti",
                exception.getMessage()
        );

        verify(commentVoteRepository).existsByCommentId(commentId);

        verify(commentRepository, never())
                .delete(any(Comment.class));
    }

}