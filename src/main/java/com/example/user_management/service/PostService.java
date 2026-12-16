package com.example.user_management.service;
import com.example.user_management.exception.PostForbiddenException;
import com.example.user_management.entities.Post;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.exception.UserNotMemberException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.user_management.exception.CommunityNotFoundException;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.example.user_management.dto.PostSummaryResponse;
import com.example.user_management.exception.PostNotFoundException;
import com.example.user_management.exception.PostNotEmptyException;
import com.example.user_management.repository.CommentRepository;
import com.example.user_management.repository.PostVoteRepository;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;
    private final CommentRepository commentRepository;
    private final PostVoteRepository postVoteRepository;


    public PostService(
            PostRepository postRepository,
            UserRepository userRepository,
            CommunityRepository communityRepository,
            MembershipRepository membershipRepository,
            CommentRepository commentRepository,
            PostVoteRepository postVoteRepository) {

        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.membershipRepository = membershipRepository;
        this.commentRepository = commentRepository;
        this.postVoteRepository = postVoteRepository;
    }

    @Transactional
    public Post createPost(Post post) {

        if (!userRepository.existsById(post.getUserId())) {
            throw new IllegalArgumentException(
                    "Utente non trovato"
            );
        }

        if (!communityRepository.existsById(post.getCommunityId())) {
            throw new CommunityNotFoundException(
                    "Community non trovata"
            );
        }

        if (!membershipRepository.existsByUserIdAndCommunityId(
                post.getUserId(),
                post.getCommunityId())) {

            throw new UserNotMemberException(
                    "L'utente non è iscritto alla community"
            );
        }

        post.setId(null);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(null);

        return postRepository.save(post);
    }

    public Post getPostById(Long postId) {

        return postRepository.findById(postId)
                .orElse(null);
    }

    @Transactional
    public Post updatePost(
            Long postId,
            Long userId,
            String title,
            String content) {

        Post post = postRepository.findById(postId)
                .orElse(null);

        if (post == null) {
            return null;
        }

        if (!post.getUserId().equals(userId)) {
            throw new PostForbiddenException(
                    "Non sei autorizzato a modificare questo post"
            );
        }

        post.setTitle(title);
        post.setContent(content);
        post.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(post);
    }

    @Transactional
    public boolean deletePost(Long postId, Long userId) {

        Post post = postRepository.findById(postId)
                .orElse(null);

        if (post == null) {
            return false;
        }

        // Verifica autore
        if (!post.getUserId().equals(userId)) {
            throw new PostForbiddenException(
                    "Non sei autorizzato a eliminare questo post"
            );
        }

        // Verifica commenti
        if (commentRepository.existsByPostId(postId)) {
            throw new PostNotEmptyException(
                    "Impossibile eliminare un post con commenti"
            );
        }

        // Verifica voti
        if (postVoteRepository.existsByPostId(postId)) {
            throw new PostNotEmptyException(
                    "Impossibile eliminare un post con voti"
            );
        }

        postRepository.delete(post);

        return true;
    }

    @Transactional(readOnly = true)
    public long getPostScore(Long postId) {

        return postVoteRepository.calculateScoreByPostId(postId);
    }

    @Transactional(readOnly = true)
    public Page<Post> getAllPosts(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Parametri di paginazione non validi"
            );
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt"
                ).and(Sort.by(
                        Sort.Direction.DESC,
                        "id"
                ))
        );

        return postRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Post> getPostsByCommunity(
            Long communityId,
            int page,
            int size) {

        if (communityId == null || communityId <= 0) {
            throw new IllegalArgumentException(
                    "Identificativo community non valido"
            );
        }

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Parametri di paginazione non validi"
            );
        }

        if (!communityRepository.existsById(communityId)) {
            throw new CommunityNotFoundException(
                    "Community non trovata"
            );
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt"
                ).and(Sort.by(
                        Sort.Direction.DESC,
                        "id"
                ))
        );

        return postRepository.findByCommunityId(
                communityId,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public PostSummaryResponse getPostSummary(Long postId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new PostNotFoundException("Post non trovato")
                );

        Long score =
                postVoteRepository.calculateScoreByPostId(postId);

        long commentCount =
                commentRepository.countByPostId(postId);

        return new PostSummaryResponse(
                post.getId(),
                post.getUserId(),
                post.getCommunityId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                score != null ? score : 0L,
                commentCount
        );
    }

    @Transactional(readOnly = true)
    public Page<PostSummaryResponse> getPostSummaries(
            int page,
            int size) {

        Page<Post> posts = getAllPosts(page, size);

        return posts.map(post ->
                getPostSummary(post.getId())
        );
    }
}