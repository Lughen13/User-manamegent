package com.example.user_management.service;

import com.example.user_management.entities.CommentVote;
import com.example.user_management.repository.CommentVoteRepository;
import com.example.user_management.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.example.user_management.repository.CommentRepository;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Optional;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentVoteServiceTest {

    @Mock
    private CommentVoteRepository commentVoteRepository;

    @InjectMocks
    private CommentVoteService commentVoteService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CommentRepository commentRepository;

    @Test
    void saveVote_shouldCreateUpvote_whenUserHasNotVoted() {

        // ARRANGE
        Long userId = 1L;
        Long commentId = 5L;

        when(commentVoteRepository.findByUserIdAndCommentId(
                userId, commentId))
                .thenReturn(Optional.empty());

        when(commentVoteRepository.save(any(CommentVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(commentRepository.existsById(commentId))
                .thenReturn(true);

        // ACT
        CommentVote result = commentVoteService.saveVote(
                userId,
                commentId,
                (short) 1
        );

        // ASSERT
        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals(commentId, result.getCommentId());
        assertEquals((short) 1, result.getValue());
        assertNotNull(result.getCreatedAt());

        verify(commentVoteRepository)
                .findByUserIdAndCommentId(userId, commentId);

        verify(commentVoteRepository)
                .save(any(CommentVote.class));
    }

    @Test
    void saveVote_shouldCreateDownvote_whenUserHasNotVoted() {

        // ARRANGE
        Long userId = 1L;
        Long commentId = 5L;

        when(commentVoteRepository.findByUserIdAndCommentId(
                userId, commentId))
                .thenReturn(Optional.empty());

        when(commentVoteRepository.save(any(CommentVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(commentRepository.existsById(commentId))
                .thenReturn(true);

        // ACT
        CommentVote result = commentVoteService.saveVote(
                userId,
                commentId,
                (short) -1
        );

        // ASSERT
        assertNotNull(result);

        assertEquals(userId, result.getUserId());
        assertEquals(commentId, result.getCommentId());
        assertEquals((short) -1, result.getValue());

        assertNotNull(result.getCreatedAt());

        verify(commentVoteRepository)
                .findByUserIdAndCommentId(userId, commentId);

        verify(commentVoteRepository)
                .save(any(CommentVote.class));
    }

    @Test
    void saveVote_shouldUpdateExistingVote() {

        // ARRANGE
        Long userId = 1L;
        Long commentId = 5L;

        CommentVote existingVote = new CommentVote();
        existingVote.setId(10L);
        existingVote.setUserId(userId);
        existingVote.setCommentId(commentId);
        existingVote.setValue((short) 1);

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        existingVote.setCreatedAt(createdAt);

        when(commentVoteRepository.findByUserIdAndCommentId(
                userId, commentId))
                .thenReturn(Optional.of(existingVote));

        when(commentVoteRepository.save(any(CommentVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(commentRepository.existsById(commentId))
                .thenReturn(true);

        // ACT
        CommentVote result = commentVoteService.saveVote(
                userId,
                commentId,
                (short) -1
        );

        // ASSERT
        assertNotNull(result);

        // Il voto viene aggiornato
        assertEquals((short) -1, result.getValue());

        // L'ID rimane invariato
        assertEquals(10L, result.getId());

        // Autore e commento rimangono invariati
        assertEquals(userId, result.getUserId());
        assertEquals(commentId, result.getCommentId());

        // La data originale viene conservata
        assertEquals(createdAt, result.getCreatedAt());

        verify(commentVoteRepository)
                .findByUserIdAndCommentId(userId, commentId);

        verify(commentVoteRepository)
                .save(existingVote);
    }

    @ParameterizedTest
    @ValueSource(shorts = {0, 2, -2})
    void saveVote_shouldThrowException_whenValueIsInvalid(short value) {

        Long userId = 1L;
        Long commentId = 5L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commentVoteService.saveVote(
                        userId,
                        commentId,
                        value
                )
        );

        assertEquals(
                "Il voto deve essere +1 oppure -1",
                exception.getMessage()
        );

        verifyNoInteractions(commentVoteRepository);
    }

    @Test
    void saveVote_shouldThrowException_whenUserDoesNotExist() {

        // ARRANGE
        Long userId = 99L;
        Long commentId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commentVoteService.saveVote(
                        userId,
                        commentId,
                        (short) 1
                )
        );

        assertEquals(
                "Utente non trovato",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);

        verifyNoInteractions(commentVoteRepository);
    }

    @Test
    void saveVote_shouldThrowException_whenCommentDoesNotExist() {

        // ARRANGE
        Long userId = 1L;
        Long commentId = 99L;

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(commentRepository.existsById(commentId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> commentVoteService.saveVote(
                        userId,
                        commentId,
                        (short) 1
                )
        );

        assertEquals(
                "Commento non trovato",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);
        verify(commentRepository).existsById(commentId);

        verifyNoInteractions(commentVoteRepository);
    }

    @Test
    void deleteVote_shouldReturnTrue_whenVoteExists() {

        // ARRANGE
        Long userId = 1L;
        Long commentId = 5L;

        CommentVote existingVote = new CommentVote();
        existingVote.setId(10L);
        existingVote.setUserId(userId);
        existingVote.setCommentId(commentId);
        existingVote.setValue((short) 1);

        when(commentVoteRepository.findByUserIdAndCommentId(
                userId, commentId))
                .thenReturn(Optional.of(existingVote));

        // ACT
        boolean result = commentVoteService.deleteVote(
                userId,
                commentId
        );

        // ASSERT
        assertTrue(result);

        verify(commentVoteRepository)
                .findByUserIdAndCommentId(userId, commentId);

        verify(commentVoteRepository)
                .delete(existingVote);
    }

    @Test
    void deleteVote_shouldReturnFalse_whenVoteDoesNotExist() {

        // ARRANGE
        Long userId = 1L;
        Long commentId = 99L;

        when(commentVoteRepository.findByUserIdAndCommentId(
                userId, commentId))
                .thenReturn(Optional.empty());

        // ACT
        boolean result = commentVoteService.deleteVote(
                userId,
                commentId
        );

        // ASSERT
        assertFalse(result);

        verify(commentVoteRepository)
                .findByUserIdAndCommentId(userId, commentId);

        verify(commentVoteRepository, never())
                .delete(any(CommentVote.class));
    }

    @Test
    void getScore_shouldReturnSumOfVotes() {

        // ARRANGE
        Long commentId = 5L;

        when(commentVoteRepository.calculateScoreByCommentId(commentId))
                .thenReturn(2L);

        // ACT
        int result = commentVoteService.getScore(commentId);

        // ASSERT
        assertEquals(2, result);

        verify(commentVoteRepository)
                .calculateScoreByCommentId(commentId);
    }
}