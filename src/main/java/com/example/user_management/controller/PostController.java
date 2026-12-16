package com.example.user_management.controller;

import com.example.user_management.entities.PostVote;
import com.example.user_management.model.VoteRequest;
import com.example.user_management.model.VoteResponse;
import com.example.user_management.service.PostVoteService;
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
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.user_management.dto.PostSummaryResponse;




@RestController
public class PostController {

    private final PostService postService;
    private final PostVoteService postVoteService;

    public PostController(
            PostService postService,
            PostVoteService postVoteService) {

        this.postService = postService;
        this.postVoteService = postVoteService;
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

    @PutMapping("/posts/{postId}/vote")
    public ResponseEntity<VoteResponse> votePost(
            @PathVariable Long postId,
            @Valid @RequestBody VoteRequest request) {

        short value = request.getValue()
                .getValue()
                .shortValue();

        PostVote savedVote = postVoteService.votePost(
                request.getUserId(),
                postId,
                value
        );

        long score = postVoteService.getPostScore(postId);

        VoteResponse response = new VoteResponse();

        response.setValue(
                VoteResponse.ValueEnum.fromValue(
                        (int) savedVote.getValue()
                )
        );

        response.setScore(Math.toIntExact(score));

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/posts/{postId}/vote")
    public ResponseEntity<Void> removePostVote(
            @PathVariable Long postId,
            @RequestParam Long userId) {

        if (postId == null || postId <= 0 ||
                userId == null || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        boolean deleted = postVoteService.removeVote(userId, postId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/posts")
    public ResponseEntity<Page<Post>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Post> posts = postService.getAllPosts(
                page,
                size
        );

        return ResponseEntity.ok(posts);
    }

    @GetMapping("/communities/{communityId}/posts")
    public ResponseEntity<Page<Post>> getPostsByCommunity(
            @PathVariable Long communityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Post> posts = postService.getPostsByCommunity(
                communityId,
                page,
                size
        );

        return ResponseEntity.ok(posts);
    }

    @GetMapping("/posts/summaries")
    public ResponseEntity<Page<PostSummaryResponse>> getPostSummaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                postService.getPostSummaries(page, size)
        );
    }

}