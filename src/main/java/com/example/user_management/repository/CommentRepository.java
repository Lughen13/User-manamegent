package com.example.user_management.repository;

import com.example.user_management.entities.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostId(Long postId);

    boolean existsByPostId(Long postId);

    long countByPostId(Long postId);

}