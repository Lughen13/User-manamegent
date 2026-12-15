package com.example.user_management.repository;

import com.example.user_management.entities.CommentVote;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CommentVoteRepositoryTest {

    @Autowired
    private CommentVoteRepository commentVoteRepository;

    @Test
    void calculateScore_shouldReturnSumOfVotes() {

        Long commentId = 5L;

        CommentVote vote1 = new CommentVote();
        vote1.setUserId(1L);
        vote1.setCommentId(commentId);
        vote1.setValue((short) 1);
        vote1.setCreatedAt(LocalDateTime.now());

        CommentVote vote2 = new CommentVote();
        vote2.setUserId(2L);
        vote2.setCommentId(commentId);
        vote2.setValue((short) 1);
        vote2.setCreatedAt(LocalDateTime.now());

        CommentVote vote3 = new CommentVote();
        vote3.setUserId(3L);
        vote3.setCommentId(commentId);
        vote3.setValue((short) -1);
        vote3.setCreatedAt(LocalDateTime.now());

        commentVoteRepository.saveAndFlush(vote1);
        commentVoteRepository.saveAndFlush(vote2);
        commentVoteRepository.saveAndFlush(vote3);

        Long score =
                commentVoteRepository.calculateScoreByCommentId(commentId);

        assertEquals(1L, score);
    }

    @Test
    void calculateScore_shouldReturnZero_whenNoVotesExist() {

        Long commentId = 99L;

        Long score =
                commentVoteRepository.calculateScoreByCommentId(commentId);

        assertNotNull(score);
        assertEquals(0L, score);
    }
}