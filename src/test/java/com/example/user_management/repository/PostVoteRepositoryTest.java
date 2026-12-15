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

    @Test
    void calculateScore_shouldReturnSumOfVotes() {

        // ARRANGE
        Long postId = 5L;

        PostVote vote1 = new PostVote();
        vote1.setUserId(1L);
        vote1.setPostId(postId);
        vote1.setValue((short) 1);

        PostVote vote2 = new PostVote();
        vote2.setUserId(2L);
        vote2.setPostId(postId);
        vote2.setValue((short) 1);

        PostVote vote3 = new PostVote();
        vote3.setUserId(3L);
        vote3.setPostId(postId);
        vote3.setValue((short) -1);

        postVoteRepository.saveAndFlush(vote1);
        postVoteRepository.saveAndFlush(vote2);
        postVoteRepository.saveAndFlush(vote3);

        // ACT
        Long score = postVoteRepository.calculateScoreByPostId(postId);

        // ASSERT
        assertEquals(1L, score);
    }

    @Test
    void calculateScore_shouldReturnZero_whenNoVotesExist() {

        // ARRANGE
        Long postId = 99L;

        // ACT
        Long score =
                postVoteRepository.calculateScoreByPostId(postId);

        // ASSERT
        assertNotNull(score);
        assertEquals(0L, score);
    }

}