package com.example.user_management.controller;

import com.example.user_management.model.Comment;
import com.example.user_management.service.CommentService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService){
        this.commentService = commentService;
    }

    @GetMapping("/posts/{postId}/comments")
    public List<Comment> getCommentsByPostId(
            @PathVariable Long postId){

        return commentService.getCommentsByPostId(postId);
    }

    @PostMapping("/posts/{postId}/comments")
    public Comment createComment(
            @PathVariable Long postId,
            @RequestBody Comment comment){

        return commentService.createComment(postId, comment);
    }

    @PutMapping("/comments/{commentId}")
    public Comment updateComment(
            @PathVariable Long commentId,
            @RequestBody Comment comment){

        return commentService.updateComment(commentId, comment);
    }

    @DeleteMapping("/comments/{commentId}")
    public void deleteComment(
            @PathVariable Long commentId){

        commentService.deleteComment(commentId);
    }
}
