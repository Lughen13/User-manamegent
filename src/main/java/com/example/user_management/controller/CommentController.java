package com.example.user_management.controller;

import com.example.user_management.api.CommentsApi;
import com.example.user_management.entities.Comment;
import com.example.user_management.model.Comments;
import com.example.user_management.model.CreateCommentRequest;
import com.example.user_management.model.UpdateCommentRequest;
import com.example.user_management.model.VoteRequest;
import com.example.user_management.model.VoteResponse;
import com.example.user_management.service.CommentService;
import com.example.user_management.service.CommentVoteService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CommentController implements CommentsApi {

    private final CommentService commentService;
    private final CommentVoteService commentVoteService;

    public CommentController(
            CommentService commentService,
            CommentVoteService commentVoteService) {

        this.commentService = commentService;
        this.commentVoteService = commentVoteService;
    }


    @GetMapping("/posts/{postId}/comments")
    public List<Comment> getCommentsByPostId(
            @PathVariable Long postId) {

        return commentService.getCommentsByPostId(postId);
    }


    @Override
    public ResponseEntity<Void> commentsCommentIdDelete(
            Integer commentId) {

        // Identificativo temporaneo per il progetto pilota
        Long userId = 1L;

        boolean deleted = commentService.deleteComment(
                commentId.longValue(),
                userId
        );

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }


    @Override
    public ResponseEntity<Comments> commentsCommentIdPut(
            Integer commentId,
            @Valid UpdateCommentRequest updateCommentRequest) {

        Comment commentData = new Comment();

        commentData.setContent(
                updateCommentRequest.getContent()
        );

        Comment updatedComment = commentService.updateComment(
                commentId.longValue(),
                1L,
                commentData
        );

        if (updatedComment == null) {
            return ResponseEntity.notFound().build();
        }

        Comments response = new Comments();

        response.setCommentId(
                updatedComment.getId().intValue()
        );

        response.setContent(
                updatedComment.getContent()
        );

        return ResponseEntity.ok(response);
    }


    @Override
    public ResponseEntity<Void> commentsCommentIdVoteDelete(
            Integer commentId) {


        Long userId = 1L;

        boolean deleted =
                commentVoteService.deleteVote(
                        userId,
                        commentId.longValue()
                );

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }


    @Override
    public ResponseEntity<VoteResponse> commentsCommentIdVotePut(
            Integer commentId,
            VoteRequest voteRequest) {


        Long userId = 1L;

        Short value =
                voteRequest
                        .getValue()
                        .getValue()
                        .shortValue();

        commentVoteService.saveVote(
                userId,
                commentId.longValue(),
                value
        );

        int score =
                commentVoteService.getScore(
                        commentId.longValue()
                );

        VoteResponse response =
                new VoteResponse();

        response.setValue(
                VoteResponse.ValueEnum.fromValue(
                        value.intValue()
                )
        );

        response.setScore(score);

        return ResponseEntity.ok(response);
    }


    @Override
    public ResponseEntity<Comments> postsPostIdCommentsPost(
            Integer postId,
           @Valid CreateCommentRequest createCommentRequest) {

        Comment comment = new Comment();

        comment.setContent(
                createCommentRequest.getContent()
        );

        comment.setUserId(1L);

        Comment savedComment =
                commentService.createComment(
                        postId.longValue(),
                        comment
                );

        Comments response =
                new Comments();

        response.setCommentId(
                savedComment.getId().intValue()
        );

        response.setPostId(
                savedComment.getPostId().intValue()
        );

        response.setContent(
                savedComment.getContent()
        );

        return ResponseEntity
                .status(201)
                .body(response);
    }
}