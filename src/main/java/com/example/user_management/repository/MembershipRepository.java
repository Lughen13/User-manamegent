package com.example.user_management.repository;

import com.example.user_management.entities.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository
        extends JpaRepository<Membership, Long> {

    // Verifica se un utente è già iscritto
    boolean existsByUserIdAndCommunityId(
            Long userId,
            Long communityId
    );

    // Recupera un'iscrizione specifica
    Optional<Membership> findByUserIdAndCommunityId(
            Long userId,
            Long communityId
    );

    // Recupera tutti gli iscritti di una community
    List<Membership> findByCommunityId(Long communityId);
    boolean existsByCommunityId(Long communityId);

    // Recupera tutte le iscrizioni di un utente
    List<Membership> findByUserId(Long userId);

    // Elimina un'iscrizione
    long deleteByUserIdAndCommunityId(
            Long userId,
            Long communityId
    );

    Page<Membership> findByCommunityId(
            Long communityId,
            Pageable pageable
    );
}