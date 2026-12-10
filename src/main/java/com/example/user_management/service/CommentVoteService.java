package com.example.user_management.service;

import com.example.user_management.entities.CommentVote;
import com.example.user_management.repository.CommentVoteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CommentVoteService {

    private final CommentVoteRepository commentVoteRepository;

    public CommentVoteService(CommentVoteRepository commentVoteRepository) {
        this.commentVoteRepository = commentVoteRepository;
    }

    public CommentVote saveVote(Long userId, Long commentId, Short value) {

        Optional<CommentVote> existingVote =
                commentVoteRepository.findByUserIdAndCommentId(
                        userId,
                        commentId
                );

        CommentVote vote;

        if (existingVote.isPresent()) {

            vote = existingVote.get();
            vote.setValue(value);

        } else {

            vote = new CommentVote();

            vote.setUserId(userId);
            vote.setCommentId(commentId);
            vote.setValue(value);
            vote.setCreatedAt(LocalDateTime.now());
        }

        return commentVoteRepository.save(vote);
    }

    public boolean deleteVote(Long userId, Long commentId) {

        Optional<CommentVote> existingVote =
                commentVoteRepository.findByUserIdAndCommentId(
                        userId,
                        commentId
                );

        if (existingVote.isEmpty()) {
            return false;
        }

        commentVoteRepository.delete(existingVote.get());

        return true;
    }

    public int getScore(Long commentId) {

        return commentVoteRepository.findByCommentId(commentId)
                .stream()
                .mapToInt(vote -> vote.getValue().intValue())
                .sum();
    }
}