package com.example.user_management.service;

import com.example.user_management.entities.Community;
import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.exception.CommunityNotEmptyException;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.PostRepository;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommunityService {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;
    private final PostRepository postRepository;

    public CommunityService(
            CommunityRepository communityRepository,
            MembershipRepository membershipRepository,
            PostRepository postRepository) {

        this.communityRepository = communityRepository;
        this.membershipRepository = membershipRepository;
        this.postRepository = postRepository;
    }

    public List<Community> getAllCommunities() {
        return communityRepository.findAll();
    }

    public Community createCommunity(Community community) {

        community.setCreatedAt(LocalDateTime.now());

        return communityRepository.save(community);
    }

    public Community getCommunityById(Long id) {
        return communityRepository.findById(id)
                .orElse(null);
    }

    public Community updateCommunity(
            Long communityId,
            String description) {

        Community community = communityRepository
                .findById(communityId)
                .orElse(null);

        if (community == null) {
            return null;
        }

        community.setDescription(description);

        return communityRepository.save(community);
    }

    @Transactional
    public boolean deleteCommunity(Long communityId) {

        // Verifica esistenza community
        if (!communityRepository.existsById(communityId)) {
            return false;
        }

        // Verifica presenza iscritti
        if (membershipRepository.existsByCommunityId(communityId)) {
            throw new CommunityNotEmptyException(
                    "Impossibile eliminare una community con iscritti"
            );
        }

        // Verifica presenza post
        if (postRepository.existsByCommunityId(communityId)) {
            throw new CommunityNotEmptyException(
                    "Impossibile eliminare una community con post"
            );
        }

        // Eliminazione community vuota
        communityRepository.deleteById(communityId);

        return true;
    }

}