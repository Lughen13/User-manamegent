package com.example.user_management.service;

import com.example.user_management.entities.Comment;
import com.example.user_management.repository.CommentRepository;
import org.springframework.stereotype.Service;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.exception.CommentForbiddenException;
import org.springframework.transaction.annotation.Transactional;
import com.example.user_management.repository.CommentVoteRepository;
import com.example.user_management.exception.CommentNotEmptyException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentVoteRepository commentVoteRepository;

    public CommentService(
            CommentRepository commentRepository,
            UserRepository userRepository,
            PostRepository postRepository,
            CommentVoteRepository commentVoteRepository) {

        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.commentVoteRepository = commentVoteRepository;
    }

    public List<Comment> getCommentsByPostId(Long postId){
        return commentRepository.findByPostId(postId);
    }

    public Comment createComment(Long postId, Comment comment){

        if (comment.getContent() == null ||
                comment.getContent().isBlank()) {

            throw new IllegalArgumentException(
                    "Il contenuto del commento non può essere vuoto"
            );
        }

        if (comment.getContent().length() > 2000) {
            throw new IllegalArgumentException(
                    "Il contenuto del commento non può superare 2000 caratteri"
            );
        }

        if (comment.getUserId() == null ||
                comment.getUserId() <= 0) {

            throw new IllegalArgumentException(
                    "Identificativo utente non valido"
            );
        }

        if (!userRepository.existsById(comment.getUserId())) {

            throw new IllegalArgumentException(
                    "Utente non trovato"
            );
        }

        if (postId == null || postId <= 0) {
            throw new IllegalArgumentException(
                    "Identificativo post non valido"
            );
        }

        if (!postRepository.existsById(postId)) {
            throw new IllegalArgumentException(
                    "Post non trovato"
            );
        }

        comment.setPostId(postId);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(null);

        return commentRepository.save(comment);
    }

    @Transactional
    public Comment updateComment(
            Long commentId,
            Long userId,
            Comment updatedComment) {

        Comment existingComment = commentRepository.findById(commentId)
                .orElse(null);

        if (existingComment == null) {
            return null;
        }

        if (!existingComment.getUserId().equals(userId)) {
            throw new CommentForbiddenException(
                    "Non sei autorizzato a modificare questo commento"
            );
        }

        if (updatedComment.getContent() == null ||
                updatedComment.getContent().isBlank()) {
            throw new IllegalArgumentException(
                    "Il contenuto del commento non può essere vuoto"
            );
        }

        if (updatedComment.getContent().length() > 2000) {
            throw new IllegalArgumentException(
                    "Il contenuto del commento non può superare 2000 caratteri"
            );
        }

        existingComment.setContent(updatedComment.getContent());
        existingComment.setUpdatedAt(LocalDateTime.now());

        return commentRepository.save(existingComment);
    }

    @Transactional
    public boolean deleteComment(Long commentId, Long userId) {

        Comment comment = commentRepository.findById(commentId)
                .orElse(null);

        if (comment == null) {
            return false;
        }

        // Verifica autore
        if (!comment.getUserId().equals(userId)) {
            throw new CommentForbiddenException(
                    "Non sei autorizzato a eliminare questo commento"
            );
        }

        // Verifica voti associati
        if (commentVoteRepository.existsByCommentId(commentId)) {
            throw new CommentNotEmptyException(
                    "Impossibile eliminare un commento con voti"
            );
        }

        commentRepository.delete(comment);

        return true;
    }
}
