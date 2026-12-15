package com.example.user_management.service;

import com.example.user_management.entities.PostVote;
import com.example.user_management.repository.PostVoteRepository;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.repository.UserRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import com.example.user_management.exception.PostNotFoundException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostVoteServiceTest {

    @Mock
    private PostVoteRepository postVoteRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PostVoteService postVoteService;

    @Test
    void votePost_shouldCreateUpvote_whenUserHasNotVoted() {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(postRepository.existsById(postId))
                .thenReturn(true);

        when(postVoteRepository.findByUserIdAndPostId(
                userId, postId))
                .thenReturn(Optional.empty());

        when(postVoteRepository.save(any(PostVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        PostVote result = postVoteService.votePost(
                userId,
                postId,
                (short) 1
        );

        // ASSERT
        assertNotNull(result);

        assertEquals(userId, result.getUserId());
        assertEquals(postId, result.getPostId());
        assertEquals((short) 1, result.getValue());

        verify(userRepository).existsById(userId);
        verify(postRepository).existsById(postId);

        verify(postVoteRepository)
                .findByUserIdAndPostId(userId, postId);

        verify(postVoteRepository)
                .save(any(PostVote.class));
    }

    @Test
    void votePost_shouldCreateDownvote_whenUserHasNotVoted() {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(postRepository.existsById(postId))
                .thenReturn(true);

        when(postVoteRepository.findByUserIdAndPostId(
                userId, postId))
                .thenReturn(Optional.empty());

        when(postVoteRepository.save(any(PostVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        PostVote result = postVoteService.votePost(
                userId,
                postId,
                (short) -1
        );

        // ASSERT
        assertNotNull(result);

        assertEquals(userId, result.getUserId());
        assertEquals(postId, result.getPostId());
        assertEquals((short) -1, result.getValue());

        verify(userRepository).existsById(userId);
        verify(postRepository).existsById(postId);

        verify(postVoteRepository)
                .findByUserIdAndPostId(userId, postId);

        verify(postVoteRepository)
                .save(any(PostVote.class));
    }

    @Test
    void votePost_shouldUpdateExistingVote() {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        PostVote existingVote = new PostVote();
        existingVote.setId(10L);
        existingVote.setUserId(userId);
        existingVote.setPostId(postId);
        existingVote.setValue((short) 1);

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(postRepository.existsById(postId))
                .thenReturn(true);

        when(postVoteRepository.findByUserIdAndPostId(
                userId, postId))
                .thenReturn(Optional.of(existingVote));

        when(postVoteRepository.save(any(PostVote.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        PostVote result = postVoteService.votePost(
                userId,
                postId,
                (short) -1
        );

        // ASSERT
        assertNotNull(result);

        // L'ID deve rimanere invariato
        assertEquals(10L, result.getId());

        // Il voto deve essere aggiornato
        assertEquals((short) -1, result.getValue());

        assertEquals(userId, result.getUserId());
        assertEquals(postId, result.getPostId());

        // Verifichiamo che venga salvato il record esistente
        verify(postVoteRepository).save(existingVote);

        verify(postVoteRepository)
                .findByUserIdAndPostId(userId, postId);
    }

    @ParameterizedTest
    @ValueSource(shorts = {0, 2, -2})
    void votePost_shouldThrowException_whenValueIsInvalid(short value) {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> postVoteService.votePost(
                        userId,
                        postId,
                        value
                )
        );

        assertEquals(
                "Il voto deve essere +1 oppure -1",
                exception.getMessage()
        );

        // Nessun Repository deve essere interrogato
        verifyNoInteractions(userRepository);
        verifyNoInteractions(postRepository);
        verifyNoInteractions(postVoteRepository);
    }

    @Test
    void votePost_shouldThrowException_whenUserDoesNotExist() {

        // ARRANGE
        Long userId = 99L;
        Long postId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> postVoteService.votePost(
                        userId,
                        postId,
                        (short) 1
                )
        );

        assertEquals(
                "Utente non trovato",
                exception.getMessage()
        );

        // Verifichiamo il controllo sull'utente
        verify(userRepository).existsById(userId);

        // Il post non deve essere interrogato
        verifyNoInteractions(postRepository);

        // Nessun voto deve essere cercato o salvato
        verifyNoInteractions(postVoteRepository);
    }

    @Test
    void votePost_shouldThrowException_whenPostDoesNotExist() {

        // ARRANGE
        Long userId = 1L;
        Long postId = 99L;

        // L'utente esiste
        when(userRepository.existsById(userId))
                .thenReturn(true);

        // Il post non esiste
        when(postRepository.existsById(postId))
                .thenReturn(false);

        // ACT + ASSERT
        PostNotFoundException exception = assertThrows(
                PostNotFoundException.class,
                () -> postVoteService.votePost(
                        userId,
                        postId,
                        (short) 1
                )
        );

        assertEquals(
                "Post non trovato",
                exception.getMessage()
        );

        // Verifichiamo i controlli eseguiti
        verify(userRepository).existsById(userId);
        verify(postRepository).existsById(postId);

        // Nessun voto deve essere cercato o salvato
        verifyNoInteractions(postVoteRepository);
    }

    @Test
    void removeVote_shouldReturnTrue_whenVoteExists() {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        PostVote existingVote = new PostVote();
        existingVote.setId(10L);
        existingVote.setUserId(userId);
        existingVote.setPostId(postId);
        existingVote.setValue((short) 1);

        when(postVoteRepository.findByUserIdAndPostId(
                userId, postId))
                .thenReturn(Optional.of(existingVote));

        // ACT
        boolean result = postVoteService.removeVote(userId, postId);

        // ASSERT
        assertTrue(result);

        verify(postVoteRepository)
                .findByUserIdAndPostId(userId, postId);

        verify(postVoteRepository).delete(existingVote);
    }

    @Test
    void removeVote_shouldReturnFalse_whenVoteDoesNotExist() {

        // ARRANGE
        Long userId = 1L;
        Long postId = 99L;

        when(postVoteRepository.findByUserIdAndPostId(
                userId, postId))
                .thenReturn(Optional.empty());

        // ACT
        boolean result = postVoteService.removeVote(userId, postId);

        // ASSERT
        assertFalse(result);

        verify(postVoteRepository, never())
                .delete(any(PostVote.class));
    }

    @Test
    void getPostScore_shouldReturnSumOfVotes() {

        // ARRANGE
        Long postId = 5L;

        when(postVoteRepository.calculateScoreByPostId(postId))
                .thenReturn(2L);

        // ACT
        long result = postVoteService.getPostScore(postId);

        // ASSERT
        assertEquals(2L, result);

        verify(postVoteRepository)
                .calculateScoreByPostId(postId);
    }


}