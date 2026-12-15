package com.example.user_management.controller;

import com.example.user_management.service.CommentService;
import com.example.user_management.service.CommentVoteService;
import com.example.user_management.exception.GlobalExceptionHandler;
import com.example.user_management.exception.CommentForbiddenException;
import com.example.user_management.exception.CommentNotEmptyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.time.LocalDateTime;
import com.example.user_management.entities.Comment;
import org.springframework.http.MediaType;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CommentControllerTest {

    private MockMvc mockMvc;
    private CommentService commentService;
    private CommentVoteService commentVoteService;

    @BeforeEach
    void setUp() {

        commentService = mock(CommentService.class);
        commentVoteService = mock(CommentVoteService.class);

        CommentController controller = new CommentController(
                commentService,
                commentVoteService
        );

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deleteComment_shouldReturn403_whenUserIsNotAuthor()
            throws Exception {

        when(commentService.deleteComment(1L, 1L))
                .thenThrow(new CommentForbiddenException(
                        "Non sei autorizzato a eliminare questo commento"
                ));

        mockMvc.perform(delete("/comments/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Non sei autorizzato a eliminare questo commento"));

        verify(commentService).deleteComment(1L, 1L);
    }

    @Test
    void deleteComment_shouldReturn404_whenCommentDoesNotExist()
            throws Exception {

        // ARRANGE
        when(commentService.deleteComment(99L, 1L))
                .thenReturn(false);

        // ACT + ASSERT
        mockMvc.perform(delete("/comments/99"))
                .andExpect(status().isNotFound());

        verify(commentService).deleteComment(99L, 1L);
    }

    @Test
    void deleteComment_shouldReturn204_whenUserIsAuthor()
            throws Exception {

        // ARRANGE
        when(commentService.deleteComment(1L, 1L))
                .thenReturn(true);

        // ACT + ASSERT
        mockMvc.perform(delete("/comments/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(commentService).deleteComment(1L, 1L);
    }

    @Test
    void updateComment_shouldReturn200_whenUserIsAuthor()
            throws Exception {

        // ARRANGE
        Comment updatedComment = new Comment();
        updatedComment.setId(1L);
        updatedComment.setUserId(1L);
        updatedComment.setPostId(5L);
        updatedComment.setContent("Commento aggiornato");
        updatedComment.setCreatedAt(
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );
        updatedComment.setUpdatedAt(LocalDateTime.now());

        Comment commentData = new Comment();
        commentData.setContent("Commento aggiornato");

        when(commentService.updateComment(
                eq(1L),
                eq(1L),
                any(Comment.class)
        )).thenReturn(updatedComment);

        String requestJson = """
            {
                "content": "Commento aggiornato"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.commentId").value(1))
                .andExpect(jsonPath("$.content")
                        .value("Commento aggiornato"));

        verify(commentService).updateComment(
                eq(1L),
                eq(1L),
                any(Comment.class)
        );
    }

    @Test
    void updateComment_shouldReturn404_whenCommentDoesNotExist()
            throws Exception {

        when(commentService.updateComment(
                eq(99L),
                eq(1L),
                any(Comment.class)
        )).thenReturn(null);

        String requestJson = """
            {
                "content": "Nuovo contenuto"
            }
            """;

        mockMvc.perform(put("/comments/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound());

        verify(commentService).updateComment(
                eq(99L),
                eq(1L),
                any(Comment.class)
        );
    }

    @Test
    void updateComment_shouldReturn403_whenUserIsNotAuthor()
            throws Exception {

        // ARRANGE
        when(commentService.updateComment(
                eq(1L),
                eq(1L),
                any(Comment.class)
        )).thenThrow(new CommentForbiddenException(
                "Non sei autorizzato a modificare questo commento"
        ));

        String requestJson = """
            {
                "content": "Commento modificato"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Non sei autorizzato a modificare questo commento"));

        verify(commentService).updateComment(
                eq(1L),
                eq(1L),
                any(Comment.class)
        );
    }

    @Test
    void updateComment_shouldReturn400_whenContentIsEmpty()
            throws Exception {

        String requestJson = """
            {
                "content": ""
            }
            """;

        mockMvc.perform(put("/comments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(commentService, never())
                .updateComment(
                        anyLong(),
                        anyLong(),
                        any(Comment.class)
                );
    }

    @Test
    void createComment_shouldReturn201_whenDataIsValid()
            throws Exception {

        // ARRANGE
        Long postId = 5L;

        Comment savedComment = new Comment();
        savedComment.setId(10L);
        savedComment.setPostId(postId);
        savedComment.setUserId(1L);
        savedComment.setContent("Il mio primo commento");
        savedComment.setCreatedAt(LocalDateTime.now());

        when(commentService.createComment(
                eq(postId),
                any(Comment.class)
        )).thenReturn(savedComment);

        String requestJson = """
            {
                "content": "Il mio primo commento"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/posts/5/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.commentId").value(10))
                .andExpect(jsonPath("$.postId").value(5))
                .andExpect(jsonPath("$.content")
                        .value("Il mio primo commento"));

        verify(commentService).createComment(
                eq(postId),
                any(Comment.class)
        );
    }

    @Test
    void createComment_shouldReturn400_whenContentIsEmpty()
            throws Exception {

        String requestJson = """
            {
                "content": ""
            }
            """;

        mockMvc.perform(post("/posts/5/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(commentService, never())
                .createComment(
                        anyLong(),
                        any(Comment.class)
                );
    }

    @Test
    void getCommentsByPostId_shouldReturn200_withComments()
            throws Exception {

        // ARRANGE
        Long postId = 5L;

        Comment comment1 = new Comment();
        comment1.setId(1L);
        comment1.setPostId(postId);
        comment1.setUserId(10L);
        comment1.setContent("Primo commento");
        comment1.setCreatedAt(LocalDateTime.now());

        Comment comment2 = new Comment();
        comment2.setId(2L);
        comment2.setPostId(postId);
        comment2.setUserId(20L);
        comment2.setContent("Secondo commento");
        comment2.setCreatedAt(LocalDateTime.now());

        when(commentService.getCommentsByPostId(postId))
                .thenReturn(List.of(comment1, comment2));

        // ACT + ASSERT
        mockMvc.perform(get("/posts/5/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].content")
                        .value("Primo commento"))
                .andExpect(jsonPath("$[1].content")
                        .value("Secondo commento"))
                .andExpect(jsonPath("$[0].postId").value(5))
                .andExpect(jsonPath("$[1].postId").value(5));

        verify(commentService).getCommentsByPostId(postId);
    }

    @Test
    void getCommentsByPostId_shouldReturn200_whenNoCommentsExist()
            throws Exception {

        // ARRANGE
        Long postId = 5L;

        when(commentService.getCommentsByPostId(postId))
                .thenReturn(List.of());

        // ACT + ASSERT
        mockMvc.perform(get("/posts/5/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(commentService).getCommentsByPostId(postId);
    }

    @Test
    void deleteComment_shouldReturn409_whenVotesExist()
            throws Exception {

        // ARRANGE
        Long commentId = 1L;
        Long userId = 1L;

        when(commentService.deleteComment(commentId, userId))
                .thenThrow(new CommentNotEmptyException(
                        "Impossibile eliminare un commento con voti"
                ));

        // ACT + ASSERT
        mockMvc.perform(delete("/comments/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Impossibile eliminare un commento con voti"));

        verify(commentService).deleteComment(commentId, userId);
    }

}