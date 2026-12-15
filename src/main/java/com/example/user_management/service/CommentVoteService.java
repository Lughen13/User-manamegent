package com.example.user_management.service;

import com.example.user_management.entities.CommentVote;
import com.example.user_management.repository.CommentVoteRepository;
import org.springframework.stereotype.Service;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CommentVoteService {

    private final CommentVoteRepository commentVoteRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;


    public CommentVoteService(
            CommentVoteRepository commentVoteRepository,
            UserRepository userRepository,
            CommentRepository commentRepository) {

        this.commentVoteRepository = commentVoteRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
    }

    public CommentVote saveVote(Long userId, Long commentId, Short value) {

        if (value == null || (value != 1 && value != -1)) {
            throw new IllegalArgumentException(
                    "Il voto deve essere +1 oppure -1"
            );
        }

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "Identificativo utente non valido"
            );
        }

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "Utente non trovato"
            );
        }

        if (commentId == null || commentId <= 0) {
            throw new IllegalArgumentException(
                    "Identificativo commento non valido"
            );
        }

        if (!commentRepository.existsById(commentId)) {
            throw new IllegalArgumentException(
                    "Commento non trovato"
            );
        }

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

    @Transactional(readOnly = true)
    public int getScore(Long commentId) {

        Long score =
                commentVoteRepository.calculateScoreByCommentId(commentId);

        return Math.toIntExact(score != null ? score : 0L);
    }
}