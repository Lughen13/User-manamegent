package com.example.user_management.service;

import com.example.user_management.entities.PostVote;
import com.example.user_management.repository.PostVoteRepository;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.exception.PostNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PostVoteService {

    private final PostVoteRepository postVoteRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostVoteService(
            PostVoteRepository postVoteRepository,
            PostRepository postRepository,
            UserRepository userRepository) {

        this.postVoteRepository = postVoteRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PostVote votePost(
            Long userId,
            Long postId,
            short value) {

        // Validazione del voto
        if (value != 1 && value != -1) {
            throw new IllegalArgumentException(
                    "Il voto deve essere +1 oppure -1"
            );
        }

        // Verifica utente
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "Utente non trovato"
            );
        }

        // Verifica post
        if (!postRepository.existsById(postId)) {
            throw new PostNotFoundException(
                    "Post non trovato"
            );
        }

        // Recupera un eventuale voto esistente
        Optional<PostVote> existingVote =
                postVoteRepository.findByUserIdAndPostId(
                        userId, postId
                );

        if (existingVote.isPresent()) {

            PostVote vote = existingVote.get();

            vote.setValue(value);

            return postVoteRepository.save(vote);
        }

        // Crea un nuovo voto
        PostVote vote = new PostVote();

        vote.setUserId(userId);
        vote.setPostId(postId);
        vote.setValue(value);

        return postVoteRepository.save(vote);
    }

    @Transactional
    public boolean removeVote(Long userId, Long postId) {

        Optional<PostVote> existingVote =
                postVoteRepository.findByUserIdAndPostId(
                        userId, postId
                );

        if (existingVote.isEmpty()) {
            return false;
        }

        postVoteRepository.delete(existingVote.get());

        return true;
    }

    @Transactional(readOnly = true)
    public long getPostScore(Long postId) {

        Long score = postVoteRepository.calculateScoreByPostId(postId);

        return score != null ? score : 0L;
    }

}