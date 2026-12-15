package com.example.user_management.repository;

import com.example.user_management.entities.CommentVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Query("""
    SELECT COALESCE(SUM(v.value), 0)
    FROM CommentVote v
    WHERE v.commentId = :commentId
    """)
    Long calculateScoreByCommentId(
            @Param("commentId") Long commentId
    );
}
