package com.example.user_management.repository;

import com.example.user_management.entities.PostVote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostVoteRepository
        extends JpaRepository<PostVote, Long> {

    boolean existsByPostId(Long postId);

    boolean existsByUserIdAndPostId(
            Long userId,
            Long postId
    );

    Optional<PostVote> findByUserIdAndPostId(
            Long userId,
            Long postId
    );

    List<PostVote> findByPostId(Long postId);
}