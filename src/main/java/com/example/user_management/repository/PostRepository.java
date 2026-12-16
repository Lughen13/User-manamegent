package com.example.user_management.repository;

import com.example.user_management.entities.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByUserId(Long userId);

    List<Post> findByCommunityId(Long communityId);

    boolean existsByCommunityId(Long communityId);

    Page<Post> findByCommunityId(
            Long communityId,
            Pageable pageable
    );
}