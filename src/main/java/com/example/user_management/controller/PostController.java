package com.example.user_management.controller;

import com.example.user_management.entities.Post;
import com.example.user_management.model.CreatePostRequest;
import com.example.user_management.service.PostService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.user_management.model.UpdatePostRequest;
import org.springframework.web.bind.annotation.PutMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping("/posts")
    public ResponseEntity<Post> createPost(
            @Valid @RequestBody CreatePostRequest request) {

        Post post = new Post();

        post.setUserId(request.getUserId());
        post.setCommunityId(request.getCommunityId());
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());

        Post savedPost = postService.createPost(post);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedPost);
    }

    @GetMapping("/posts/{postId}")
    public ResponseEntity<Post> getPostById(
            @PathVariable Long postId) {

        Post post = postService.getPostById(postId);

        if (post == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(post);
    }

    @PutMapping("/posts/{postId}")
    public ResponseEntity<Post> updatePost(
            @PathVariable Long postId,
            @Valid @RequestBody UpdatePostRequest request) {

        Post updatedPost = postService.updatePost(
                postId,
                request.getUserId(),
                request.getTitle(),
                request.getContent()
        );

        if (updatedPost == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedPost);
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long postId,
            @RequestParam Long userId) {

        if (postId <= 0 || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        boolean deleted = postService.deletePost(postId, userId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

}