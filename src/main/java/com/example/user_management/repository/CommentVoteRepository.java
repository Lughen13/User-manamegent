package com.example.user_management.repository;

import com.example.user_management.entities.CommentVote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentVoteRepository
        extends JpaRepository<CommentVote, Long> {

    Optional<CommentVote> findByUserIdAndCommentId(
            Long userId,
            Long commentId
    );

    List<CommentVote> findByCommentId(Long commentId);

    boolean existsByCommentId(Long commentId);
}
