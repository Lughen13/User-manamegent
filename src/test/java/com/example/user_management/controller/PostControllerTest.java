package com.example.user_management.controller;

import com.example.user_management.entities.Post;
import com.example.user_management.service.PostService;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import com.example.user_management.entities.PostVote;
import com.example.user_management.service.PostVoteService;
import com.example.user_management.exception.PostNotEmptyException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.example.user_management.exception.PostForbiddenException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.example.user_management.exception.UserNotMemberException;
import com.example.user_management.exception.GlobalExceptionHandler;
import java.time.LocalDateTime;
import com.example.user_management.exception.PostNotFoundException;
import com.example.user_management.exception.CommunityNotFoundException;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PostControllerTest {

    private MockMvc mockMvc;
    private PostService postService;
    private PostVoteService postVoteService;

    @BeforeEach
    void setUp() {

        postService = mock(PostService.class);
        postVoteService = mock(PostVoteService.class);

        PostController controller =
                new PostController(postService, postVoteService);

        // Configuriamo la validazione
        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        // Configuriamo MockMvc
        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createPost_shouldReturn201_whenDataIsValid()
            throws Exception {

        Post savedPost = new Post();

        savedPost.setId(1L);
        savedPost.setUserId(1L);
        savedPost.setCommunityId(1L);
        savedPost.setTitle("Il mio primo post");
        savedPost.setContent("Sto imparando Spring Boot con Teddit");
        savedPost.setCreatedAt(LocalDateTime.now());

        when(postService.createPost(any(Post.class)))
                .thenReturn(savedPost);

        String requestJson = """
                {
                    "userId": 1,
                    "communityId": 1,
                    "title": "Il mio primo post",
                    "content": "Sto imparando Spring Boot con Teddit"
                }
                """;

        mockMvc.perform(post("/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Il mio primo post"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.communityId").value(1));

        verify(postService).createPost(any(Post.class));
    }

    @Test
    void createPost_shouldReturn400_whenTitleIsEmpty()
            throws Exception {

        // ARRANGE
        String requestJson = """
            {
                "userId": 1,
                "communityId": 1,
                "title": "",
                "content": "Contenuto valido"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        // Il Service non deve essere chiamato
        verify(postService, never())
                .createPost(any(Post.class));
    }

    @Test
    void createPost_shouldReturn403_whenUserIsNotMember()
            throws Exception {

        when(postService.createPost(any(Post.class)))
                .thenThrow(new UserNotMemberException(
                        "L'utente non è iscritto alla community"
                ));

        String requestJson = """
            {
                "userId": 1,
                "communityId": 5,
                "title": "Post di prova",
                "content": "Contenuto valido"
            }
            """;

        mockMvc.perform(post("/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("L'utente non è iscritto alla community"));

        verify(postService).createPost(any(Post.class));
    }

    @Test
    void createPost_shouldReturn404_whenCommunityDoesNotExist()
            throws Exception {

        // ARRANGE
        when(postService.createPost(any(Post.class)))
                .thenThrow(new CommunityNotFoundException(
                        "Community non trovata"
                ));

        String requestJson = """
            {
                "userId": 1,
                "communityId": 99,
                "title": "Post di prova",
                "content": "Contenuto valido"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Community non trovata"));

        verify(postService).createPost(any(Post.class));
    }

    @Test
    void getPostById_shouldReturn200_whenPostExists()
            throws Exception {

        // ARRANGE
        Post post = new Post();

        post.setId(1L);
        post.setUserId(1L);
        post.setCommunityId(5L);
        post.setTitle("Il mio primo post");
        post.setContent("Sto imparando Spring Boot");
        post.setCreatedAt(LocalDateTime.now());

        when(postService.getPostById(1L))
                .thenReturn(post);

        // ACT + ASSERT
        mockMvc.perform(get("/posts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title")
                        .value("Il mio primo post"))
                .andExpect(jsonPath("$.content")
                        .value("Sto imparando Spring Boot"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.communityId").value(5));

        verify(postService).getPostById(1L);
    }

    @Test
    void getPostById_shouldReturn404_whenPostDoesNotExist()
            throws Exception {

        // ARRANGE
        Long postId = 99L;

        when(postService.getPostById(postId))
                .thenReturn(null);

        // ACT + ASSERT
        mockMvc.perform(get("/posts/99"))
                .andExpect(status().isNotFound());

        verify(postService).getPostById(postId);
    }

    @Test
    void updatePost_shouldReturn200_whenUserIsAuthor()
            throws Exception {

        // ARRANGE
        Post updatedPost = new Post();
        updatedPost.setId(1L);
        updatedPost.setUserId(1L);
        updatedPost.setCommunityId(5L);
        updatedPost.setTitle("Titolo aggiornato");
        updatedPost.setContent("Contenuto aggiornato");
        updatedPost.setCreatedAt(
                LocalDateTime.of(2026, 12, 14, 10, 0)
        );
        updatedPost.setUpdatedAt(LocalDateTime.now());

        when(postService.updatePost(
                1L, 1L, "Titolo aggiornato", "Contenuto aggiornato"
        )).thenReturn(updatedPost);

        String requestJson = """
            {
                "userId": 1,
                "title": "Titolo aggiornato",
                "content": "Contenuto aggiornato"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Titolo aggiornato"))
                .andExpect(jsonPath("$.content").value("Contenuto aggiornato"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.communityId").value(5))
                .andExpect(jsonPath("$.updatedAt").exists());

        verify(postService).updatePost(
                1L, 1L, "Titolo aggiornato", "Contenuto aggiornato"
        );
    }

    @Test
    void updatePost_shouldReturn404_whenPostDoesNotExist()
            throws Exception {

        when(postService.updatePost(
                99L, 1L, "Nuovo titolo", "Nuovo contenuto"
        )).thenReturn(null);

        String requestJson = """
            {
                "userId": 1,
                "title": "Nuovo titolo",
                "content": "Nuovo contenuto"
            }
            """;

        mockMvc.perform(put("/posts/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound());

        verify(postService).updatePost(
                99L, 1L, "Nuovo titolo", "Nuovo contenuto"
        );
    }

    @Test
    void updatePost_shouldReturn403_whenUserIsNotAuthor()
            throws Exception {

        // ARRANGE
        when(postService.updatePost(
                1L, 20L, "Titolo modificato", "Contenuto modificato"
        )).thenThrow(new PostForbiddenException(
                "Non sei autorizzato a modificare questo post"
        ));

        String requestJson = """
            {
                "userId": 20,
                "title": "Titolo modificato",
                "content": "Contenuto modificato"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Non sei autorizzato a modificare questo post"));

        verify(postService).updatePost(
                1L, 20L, "Titolo modificato", "Contenuto modificato"
        );
    }

    @Test
    void updatePost_shouldReturn400_whenTitleIsEmpty()
            throws Exception {

        String requestJson = """
            {
                "userId": 1,
                "title": "",
                "content": "Contenuto valido"
            }
            """;

        mockMvc.perform(put("/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(postService, never())
                .updatePost(
                        anyLong(),
                        anyLong(),
                        anyString(),
                        anyString()
                );
    }

    @Test
    void deletePost_shouldReturn204_whenUserIsAuthor()
            throws Exception {

        // ARRANGE
        when(postService.deletePost(1L, 1L))
                .thenReturn(true);

        // ACT + ASSERT
        mockMvc.perform(delete("/posts/1")
                        .param("userId", "1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(postService).deletePost(1L, 1L);
    }

    @Test
    void deletePost_shouldReturn404_whenPostDoesNotExist()
            throws Exception {

        // ARRANGE
        when(postService.deletePost(99L, 1L))
                .thenReturn(false);

        // ACT + ASSERT
        mockMvc.perform(delete("/posts/99")
                        .param("userId", "1"))
                .andExpect(status().isNotFound());

        verify(postService).deletePost(99L, 1L);
    }

    @Test
    void deletePost_shouldReturn403_whenUserIsNotAuthor()
            throws Exception {

        // ARRANGE
        when(postService.deletePost(1L, 20L))
                .thenThrow(new PostForbiddenException(
                        "Non sei autorizzato a eliminare questo post"
                ));

        // ACT + ASSERT
        mockMvc.perform(delete("/posts/1")
                        .param("userId", "20"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value("Non sei autorizzato a eliminare questo post"));

        verify(postService).deletePost(1L, 20L);
    }
    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void deletePost_shouldReturn400_whenUserIdIsInvalid(String userId)
            throws Exception {

        mockMvc.perform(delete("/posts/1")
                        .param("userId", userId))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(postService);
    }

    @Test
    void deletePost_shouldReturn400_whenUserIdIsMissing()
            throws Exception {

        mockMvc.perform(delete("/posts/1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(postService);
    }

    @Test
    void deletePost_shouldReturn409_whenCommentsExist()
            throws Exception {

        // ARRANGE
        when(postService.deletePost(1L, 10L))
                .thenThrow(new PostNotEmptyException(
                        "Impossibile eliminare un post con commenti"
                ));

        // ACT + ASSERT
        mockMvc.perform(delete("/posts/1")
                        .param("userId", "10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Impossibile eliminare un post con commenti"));

        verify(postService).deletePost(1L, 10L);
    }

    @Test
    void deletePost_shouldReturn409_whenVotesExist()
            throws Exception {

        // ARRANGE
        when(postService.deletePost(1L, 10L))
                .thenThrow(new PostNotEmptyException(
                        "Impossibile eliminare un post con voti"
                ));

        // ACT + ASSERT
        mockMvc.perform(delete("/posts/1")
                        .param("userId", "10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Impossibile eliminare un post con voti"));

        verify(postService).deletePost(1L, 10L);
    }

    @Test
    void votePost_shouldReturn200_whenVoteIsValid()
            throws Exception {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        PostVote savedVote = new PostVote();
        savedVote.setId(10L);
        savedVote.setUserId(userId);
        savedVote.setPostId(postId);
        savedVote.setValue((short) 1);

        when(postVoteService.votePost(userId, postId, (short) 1))
                .thenReturn(savedVote);

        when(postVoteService.getPostScore(postId))
                .thenReturn(3L);

        String requestJson = """
            {
                "userId": 1,
                "value": 1
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/posts/5/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(1))
                .andExpect(jsonPath("$.score").value(3));

        verify(postVoteService)
                .votePost(userId, postId, (short) 1);

        verify(postVoteService)
                .getPostScore(postId);
    }

    @Test
    void votePost_shouldReturn200_whenDownvoteIsValid()
            throws Exception {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        PostVote savedVote = new PostVote();
        savedVote.setId(10L);
        savedVote.setUserId(userId);
        savedVote.setPostId(postId);
        savedVote.setValue((short) -1);

        when(postVoteService.votePost(userId, postId, (short) -1))
                .thenReturn(savedVote);

        when(postVoteService.getPostScore(postId))
                .thenReturn(-2L);

        String requestJson = """
            {
                "userId": 1,
                "value": -1
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/posts/5/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(-1))
                .andExpect(jsonPath("$.score").value(-2));

        verify(postVoteService)
                .votePost(userId, postId, (short) -1);

        verify(postVoteService)
                .getPostScore(postId);
    }

    @Test
    void votePost_shouldReturn400_whenValueIsInvalid()
            throws Exception {

        // ARRANGE
        String requestJson = """
            {
                "userId": 1,
                "value": 0
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/posts/5/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        // Il Service non deve essere chiamato
        verify(postVoteService, never())
                .votePost(anyLong(), anyLong(), anyShort());

        verify(postVoteService, never())
                .getPostScore(anyLong());
    }

    @Test
    void votePost_shouldReturn404_whenPostDoesNotExist()
            throws Exception {

        // ARRANGE
        when(postVoteService.votePost(1L, 99L, (short) 1))
                .thenThrow(new PostNotFoundException(
                        "Post non trovato"
                ));

        String requestJson = """
            {
                "userId": 1,
                "value": 1
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/posts/99/vote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Post non trovato"));

        verify(postVoteService)
                .votePost(1L, 99L, (short) 1);

        verify(postVoteService, never())
                .getPostScore(anyLong());
    }

    @Test
    void removePostVote_shouldReturn204_whenVoteExists()
            throws Exception {

        // ARRANGE
        Long userId = 1L;
        Long postId = 5L;

        when(postVoteService.removeVote(userId, postId))
                .thenReturn(true);

        // ACT + ASSERT
        mockMvc.perform(delete("/posts/5/vote")
                        .param("userId", "1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(postVoteService).removeVote(userId, postId);
    }

    @Test
    void removePostVote_shouldReturn404_whenVoteDoesNotExist()
            throws Exception {

        when(postVoteService.removeVote(1L, 99L))
                .thenReturn(false);

        mockMvc.perform(delete("/posts/99/vote")
                        .param("userId", "1"))
                .andExpect(status().isNotFound());

        verify(postVoteService).removeVote(1L, 99L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void removePostVote_shouldReturn400_whenUserIdIsInvalid(String userId)
            throws Exception {

        mockMvc.perform(delete("/posts/5/vote")
                        .param("userId", userId))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(postVoteService);
    }

    @Test
    void removePostVote_shouldReturn400_whenUserIdIsMissing()
            throws Exception {

        mockMvc.perform(delete("/posts/5/vote"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(postVoteService);
    }
}