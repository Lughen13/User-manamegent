package com.example.user_management.service;
import com.example.user_management.exception.CommunityNotFoundException;
import com.example.user_management.entities.Post;
import com.example.user_management.exception.UserNotMemberException;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.CommentRepository;
import com.example.user_management.repository.PostVoteRepository;
import com.example.user_management.exception.PostNotEmptyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import com.example.user_management.dto.PostSummaryResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Optional;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.user_management.exception.PostForbiddenException;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CommunityRepository communityRepository;

    @Mock
    private MembershipRepository membershipRepository;

    @InjectMocks
    private PostService postService;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostVoteRepository postVoteRepository;

    @Test
    void createPost_shouldSavePost_whenUserIsMember() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        Post post = new Post();
        post.setUserId(userId);
        post.setCommunityId(communityId);
        post.setTitle("Il mio primo post");
        post.setContent("Sto imparando Spring Boot");

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        when(membershipRepository.existsByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(true);

        when(postRepository.save(any(Post.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Post result = postService.createPost(post);

        // ASSERT
        assertNotNull(result);

        assertEquals(userId, result.getUserId());
        assertEquals(communityId, result.getCommunityId());

        assertEquals(
                "Il mio primo post",
                result.getTitle()
        );

        assertEquals(
                "Sto imparando Spring Boot",
                result.getContent()
        );

        assertNotNull(result.getCreatedAt());
        assertNull(result.getUpdatedAt());

        verify(postRepository).save(any(Post.class));
    }

    @Test
    void createPost_shouldThrowException_whenUserDoesNotExist() {

        // ARRANGE
        Long userId = 99L;
        Long communityId = 5L;

        Post post = new Post();
        post.setUserId(userId);
        post.setCommunityId(communityId);
        post.setTitle("Post di prova");
        post.setContent("Contenuto del post");

        when(userRepository.existsById(userId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> postService.createPost(post)
        );

        assertEquals(
                "Utente non trovato",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);

        // Non deve controllare la community
        verifyNoInteractions(communityRepository);

        // Non deve controllare le iscrizioni
        verifyNoInteractions(membershipRepository);

        // Non deve salvare il post
        verify(postRepository, never())
                .save(any(Post.class));

    }

    @Test
    void createPost_shouldThrowException_whenCommunityDoesNotExist() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 99L;

        Post post = new Post();
        post.setUserId(userId);
        post.setCommunityId(communityId);
        post.setTitle("Post di prova");
        post.setContent("Contenuto del post");

        // L'utente esiste
        when(userRepository.existsById(userId))
                .thenReturn(true);

        // La community non esiste
        when(communityRepository.existsById(communityId))
                .thenReturn(false);

        // ACT + ASSERT
        CommunityNotFoundException exception = assertThrows(
                CommunityNotFoundException.class,
                () -> postService.createPost(post)
        );

        assertEquals(
                "Community non trovata",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);
        verify(communityRepository).existsById(communityId);

        // Non deve verificare l'iscrizione
        verifyNoInteractions(membershipRepository);

        // Non deve salvare il post
        verify(postRepository, never())
                .save(any(Post.class));
    }

    @Test
    void createPost_shouldThrowException_whenUserIsNotMember() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        Post post = new Post();
        post.setUserId(userId);
        post.setCommunityId(communityId);
        post.setTitle("Post di prova");
        post.setContent("Contenuto del post");

        // L'utente esiste
        when(userRepository.existsById(userId))
                .thenReturn(true);

        // La community esiste
        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        // L'utente NON è iscritto
        when(membershipRepository.existsByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(false);

        // ACT + ASSERT
        UserNotMemberException exception = assertThrows(
                UserNotMemberException.class,
                () -> postService.createPost(post)
        );

        assertEquals(
                "L'utente non è iscritto alla community",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);

        verify(communityRepository).existsById(communityId);

        verify(membershipRepository)
                .existsByUserIdAndCommunityId(userId, communityId);

        // Nessun post deve essere salvato
        verify(postRepository, never())
                .save(any(Post.class));
    }

    @Test
    void getPostById_shouldReturnPost_whenExists() {

        Post post = new Post();
        post.setId(1L);
        post.setTitle("Il mio primo post");

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        Post result = postService.getPostById(1L);

        assertNotNull(result);
        assertEquals("Il mio primo post", result.getTitle());

        verify(postRepository).findById(1L);
    }

    @Test
    void getPostById_shouldReturnNull_whenNotExists() {

        when(postRepository.findById(99L))
                .thenReturn(Optional.empty());

        Post result = postService.getPostById(99L);

        assertNull(result);

        verify(postRepository).findById(99L);
    }

    @Test
    void updatePost_shouldUpdateTitleAndContent_whenPostExists() {

        // ARRANGE
        Long postId = 1L;

        Post existingPost = new Post();
        existingPost.setId(postId);
        existingPost.setUserId(10L);
        existingPost.setCommunityId(5L);
        existingPost.setTitle("Vecchio titolo");
        existingPost.setContent("Vecchio contenuto");

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 10, 10, 0);

        existingPost.setCreatedAt(createdAt);

        when(postRepository.findById(postId))
                .thenReturn(Optional.of(existingPost));

        when(postRepository.save(any(Post.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Post result = postService.updatePost(
                postId,
                10L,
                "Nuovo titolo",
                "Nuovo contenuto"
        );

        // ASSERT
        assertNotNull(result);
        assertEquals("Nuovo titolo", result.getTitle());
        assertEquals("Nuovo contenuto", result.getContent());

        assertEquals(10L, result.getUserId());
        assertEquals(5L, result.getCommunityId());
        assertEquals(createdAt, result.getCreatedAt());

        assertNotNull(result.getUpdatedAt());

        verify(postRepository).findById(postId);
        verify(postRepository).save(existingPost);
    }

    @Test
    void updatePost_shouldReturnNull_whenPostDoesNotExist() {

        // ARRANGE
        Long postId = 99L;

        when(postRepository.findById(postId))
                .thenReturn(Optional.empty());

        // ACT
        Post result = postService.updatePost(
                postId,
                10L,
                "Nuovo titolo",
                "Nuovo contenuto"
        );


        // ASSERT
        assertNull(result);

        verify(postRepository).findById(postId);

        verify(postRepository, never())
                .save(any(Post.class));
    }

    @Test
    void updatePost_shouldThrowException_whenUserIsNotAuthor() {

        // ARRANGE
        Long postId = 1L;

        Post existingPost = new Post();
        existingPost.setId(postId);
        existingPost.setUserId(10L);
        existingPost.setTitle("Titolo originale");
        existingPost.setContent("Contenuto originale");

        when(postRepository.findById(postId))
                .thenReturn(Optional.of(existingPost));

        // ACT + ASSERT
        PostForbiddenException exception = assertThrows(
                PostForbiddenException.class,
                () -> postService.updatePost(
                        postId,
                        20L,
                        "Titolo modificato",
                        "Contenuto modificato"
                )
        );

        assertEquals(
                "Non sei autorizzato a modificare questo post",
                exception.getMessage()
        );

        // Nessuna modifica deve essere salvata
        verify(postRepository, never())
                .save(any(Post.class));

        // Il contenuto originale deve rimanere invariato
        assertEquals("Titolo originale", existingPost.getTitle());
        assertEquals("Contenuto originale", existingPost.getContent());
    }

    @Test
    void deletePost_shouldReturnTrue_whenUserIsAuthor() {

        Post post = new Post();
        post.setId(1L);
        post.setUserId(10L);

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        boolean result = postService.deletePost(1L, 10L);

        assertTrue(result);

        verify(postRepository).delete(post);
    }

    @Test
    void deletePost_shouldReturnFalse_whenPostDoesNotExist() {

        when(postRepository.findById(99L))
                .thenReturn(Optional.empty());

        boolean result = postService.deletePost(99L, 10L);

        assertFalse(result);

        verify(postRepository, never())
                .delete(any(Post.class));
    }

    @Test
    void deletePost_shouldThrowException_whenUserIsNotAuthor() {

        Post post = new Post();
        post.setId(1L);
        post.setUserId(10L);

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        PostForbiddenException exception = assertThrows(
                PostForbiddenException.class,
                () -> postService.deletePost(1L, 20L)
        );

        assertEquals(
                "Non sei autorizzato a eliminare questo post",
                exception.getMessage()
        );

        verify(postRepository, never())
                .delete(any(Post.class));
    }

    @Test
    void deletePost_shouldThrowException_whenCommentsExist() {

        // ARRANGE
        Long postId = 1L;
        Long userId = 10L;

        Post post = new Post();
        post.setId(postId);
        post.setUserId(userId);

        when(postRepository.findById(postId))
                .thenReturn(Optional.of(post));

        when(commentRepository.existsByPostId(postId))
                .thenReturn(true);

        // ACT + ASSERT
        PostNotEmptyException exception = assertThrows(
                PostNotEmptyException.class,
                () -> postService.deletePost(postId, userId)
        );

        assertEquals(
                "Impossibile eliminare un post con commenti",
                exception.getMessage()
        );

        verify(commentRepository).existsByPostId(postId);

        // Non deve controllare i voti
        verifyNoInteractions(postVoteRepository);

        // Non deve eliminare il post
        verify(postRepository, never())
                .delete(any(Post.class));
    }

    @Test
    void deletePost_shouldThrowException_whenVotesExist() {

        // ARRANGE
        Long postId = 1L;
        Long userId = 10L;

        Post post = new Post();
        post.setId(postId);
        post.setUserId(userId);

        when(postRepository.findById(postId))
                .thenReturn(Optional.of(post));

        // Il post non contiene commenti
        when(commentRepository.existsByPostId(postId))
                .thenReturn(false);

        // Il post contiene almeno un voto
        when(postVoteRepository.existsByPostId(postId))
                .thenReturn(true);

        // ACT + ASSERT
        PostNotEmptyException exception = assertThrows(
                PostNotEmptyException.class,
                () -> postService.deletePost(postId, userId)
        );

        assertEquals(
                "Impossibile eliminare un post con voti",
                exception.getMessage()
        );

        verify(commentRepository).existsByPostId(postId);
        verify(postVoteRepository).existsByPostId(postId);

        // Nessuna eliminazione
        verify(postRepository, never())
                .delete(any(Post.class));
    }

    @Test
    void deletePost_shouldDeletePost_whenNoCommentsOrVotesExist() {

        // ARRANGE
        Long postId = 1L;
        Long userId = 10L;

        Post post = new Post();
        post.setId(postId);
        post.setUserId(userId);
        post.setTitle("Post da eliminare");

        when(postRepository.findById(postId))
                .thenReturn(Optional.of(post));

        when(commentRepository.existsByPostId(postId))
                .thenReturn(false);

        when(postVoteRepository.existsByPostId(postId))
                .thenReturn(false);

        // ACT
        boolean result = postService.deletePost(postId, userId);

        // ASSERT
        assertTrue(result);

        verify(postRepository).findById(postId);

        verify(commentRepository).existsByPostId(postId);

        verify(postVoteRepository).existsByPostId(postId);

        verify(postRepository).delete(post);
    }

    @Test
    void getAllPosts_shouldReturnPaginatedPosts() {

        // ARRANGE
        Post post = new Post();

        post.setId(1L);
        post.setTitle("Primo post Teddit");

        Page<Post> expectedPage =
                new PageImpl<>(List.of(post));

        when(postRepository.findAll(any(Pageable.class)))
                .thenReturn(expectedPage);

        // ACT
        Page<Post> result = postService.getAllPosts(0, 10);

        // ASSERT
        assertNotNull(result);

        assertEquals(1, result.getTotalElements());

        assertEquals(
                "Primo post Teddit",
                result.getContent().get(0).getTitle()
        );

        verify(postRepository)
                .findAll(any(Pageable.class));
    }

    @Test
    void getPostsByCommunity_shouldReturnPaginatedPosts() {

        // ARRANGE
        Long communityId = 1L;

        Post post = new Post();
        post.setId(10L);
        post.setCommunityId(communityId);
        post.setTitle("Spring Boot 4");

        Page<Post> expectedPage =
                new PageImpl<>(List.of(post));

        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        when(postRepository.findByCommunityId(
                eq(communityId),
                any(Pageable.class)
        )).thenReturn(expectedPage);

        // ACT
        Page<Post> result = postService.getPostsByCommunity(
                communityId,
                0,
                10
        );

        // ASSERT
        assertEquals(1, result.getTotalElements());

        assertEquals(
                "Spring Boot 4",
                result.getContent().get(0).getTitle()
        );

        verify(communityRepository).existsById(communityId);

        verify(postRepository).findByCommunityId(
                eq(communityId),
                any(Pageable.class)
        );
    }

    @Test
    void getPostSummary_shouldReturnScoreAndCommentCount() {

        Long postId = 1L;

        Post post = new Post();
        post.setId(postId);
        post.setUserId(10L);
        post.setCommunityId(5L);
        post.setTitle("Spring Boot");
        post.setContent("Contenuto di prova");

        when(postRepository.findById(postId))
                .thenReturn(Optional.of(post));

        when(postVoteRepository.calculateScoreByPostId(postId))
                .thenReturn(3L);

        when(commentRepository.countByPostId(postId))
                .thenReturn(5L);

        PostSummaryResponse result =
                postService.getPostSummary(postId);

        assertEquals(1L, result.id());
        assertEquals(3L, result.score());
        assertEquals(5L, result.commentCount());

        verify(postRepository).findById(postId);
        verify(postVoteRepository).calculateScoreByPostId(postId);
        verify(commentRepository).countByPostId(postId);
    }

    @Test
    void getPostSummaries_shouldReturnPaginatedSummaries() {

        Post post = new Post();
        post.setId(1L);
        post.setUserId(10L);
        post.setCommunityId(5L);
        post.setTitle("Spring Boot");
        post.setContent("Contenuto di prova");

        when(postRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(post)));

        when(postRepository.findById(1L))
                .thenReturn(Optional.of(post));

        when(postVoteRepository.calculateScoreByPostId(1L))
                .thenReturn(3L);

        when(commentRepository.countByPostId(1L))
                .thenReturn(5L);

        Page<PostSummaryResponse> result =
                postService.getPostSummaries(0, 10);

        assertEquals(1, result.getTotalElements());
        assertEquals(3L, result.getContent().get(0).score());
        assertEquals(5L, result.getContent().get(0).commentCount());
    }

}