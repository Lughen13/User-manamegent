package com.example.user_management.repository;

import com.example.user_management.entities.PostVote;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PostVoteRepositoryTest {

    @Autowired
    private PostVoteRepository postVoteRepository;

    @Test
    void savePostVote_shouldPersistVote() {

        // ARRANGE
        PostVote vote = new PostVote();

        vote.setUserId(1L);
        vote.setPostId(5L);
        vote.setValue((short) 1);

        // ACT
        PostVote saved =
                postVoteRepository.saveAndFlush(vote);

        // ASSERT
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());

        assertTrue(
                postVoteRepository.existsByUserIdAndPostId(
                        1L, 5L
                )
        );

        assertEquals((short) 1, saved.getValue());
    }

    @Test
    void savePostVote_shouldFail_whenUserAlreadyVoted() {

        // ARRANGE
        PostVote vote1 = new PostVote();
        vote1.setUserId(1L);
        vote1.setPostId(5L);
        vote1.setValue((short) 1);

        PostVote vote2 = new PostVote();
        vote2.setUserId(1L);
        vote2.setPostId(5L);
        vote2.setValue((short) -1);

        postVoteRepository.saveAndFlush(vote1);

        // ACT + ASSERT
        assertThrows(
                DataIntegrityViolationException.class,
                () -> postVoteRepository.saveAndFlush(vote2)
        );
    }
}