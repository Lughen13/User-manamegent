package com.example.user_management.service;

import com.example.user_management.entities.Membership;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;

    public MembershipService(
            MembershipRepository membershipRepository,
            UserRepository userRepository,
            CommunityRepository communityRepository) {

        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
    }

    @Transactional
    public Membership joinCommunity(Long userId, Long communityId) {

        // Verifica esistenza utente
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "Utente non trovato"
            );
        }

        // Verifica esistenza community
        if (!communityRepository.existsById(communityId)) {
            throw new IllegalArgumentException(
                    "Community non trovata"
            );
        }

        // Verifica iscrizione duplicata
        if (membershipRepository.existsByUserIdAndCommunityId(
                userId, communityId)) {

            throw new IllegalStateException(
                    "Utente già iscritto alla community"
            );
        }

        // Creazione iscrizione
        Membership membership = new Membership();

        membership.setUserId(userId);
        membership.setCommunityId(communityId);
        membership.setJoinedAt(LocalDateTime.now());
        membership.setRole("MEMBER");

        return membershipRepository.save(membership);
    }

    @Transactional
    public boolean leaveCommunity(Long userId, Long communityId) {

        long deleted =
                membershipRepository.deleteByUserIdAndCommunityId(
                        userId, communityId
                );

        return deleted > 0;
    }

    public List<Membership> getMembers(Long communityId) {
        return membershipRepository.findByCommunityId(communityId);
    }

    public List<Membership> getUserMemberships(Long userId) {
        return membershipRepository.findByUserId(userId);
    }
}