package com.example.user_management.service;

import com.example.user_management.entities.Comment;
import com.example.user_management.repository.CommentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public CommentService(CommentRepository commentRepository){
        this.commentRepository = commentRepository;
    }

    public List<Comment> getCommentsByPostId(Long postId){
        return commentRepository.findByPostId(postId);
    }

    public Comment createComment(Long postId, Comment comment){
        comment.setPostId(postId);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(null);

        return commentRepository.save(comment);
    }

    public Comment updateComment(Long commentId, Comment updatedComment){

        Comment existingComment = commentRepository.findById(commentId)
                .orElse(null);

        if (existingComment == null){
            return null;
        }

        existingComment.setContent(updatedComment.getContent());
        existingComment.setUpdatedAt(LocalDateTime.now());

        return commentRepository.save(existingComment);
    }

    public void deleteComment(Long commentId){
        commentRepository.deleteById(commentId);
    }
}
