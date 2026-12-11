package com.example.user_management.service;

import com.example.user_management.entities.Membership;
import com.example.user_management.exception.CommunityNotFoundException;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;
import com.example.user_management.model.Member;
import com.example.user_management.exception.DuplicateMembershipException;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.example.user_management.entities.User;
import com.example.user_management.model.Member;
import com.example.user_management.model.MemberPage;
import com.example.user_management.exception.InvalidPaginationException;

import java.time.ZoneOffset;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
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
            throw new CommunityNotFoundException(
                    "Community non trovata"
            );
        }

        // Verifica iscrizione duplicata
        if (membershipRepository.existsByUserIdAndCommunityId(
                userId, communityId)) {

            throw new DuplicateMembershipException(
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

    public Page<Membership> getMembersPaged(
            Long communityId,
            int page,
            int size) {

        if (page < 0) {
            throw new InvalidPaginationException(
                    "Il numero di pagina non può essere negativo"
            );
        }

        if (size < 1 || size > 100) {
            throw new InvalidPaginationException(
                    "La dimensione della pagina deve essere tra 1 e 100"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        return membershipRepository.findByCommunityId(
                communityId,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public MemberPage getMembersPage(
            Long communityId,
            int page,
            int size) {

        if (!communityRepository.existsById(communityId)) {
            throw new IllegalArgumentException(
                    "Community non trovata"
            );
        }

        Page<Membership> memberships =
                getMembersPaged(communityId, page, size);

        List<Long> userIds = memberships.getContent()
                .stream()
                .map(Membership::getUserId)
                .distinct()
                .toList();

        Map<Long, User> usersById =
                userRepository.findAllById(userIds)
                        .stream()
                        .collect(Collectors.toMap(
                                User::getId,
                                Function.identity()
                        ));

        List<Member> members = memberships.getContent()
                .stream()
                .map(membership -> {

                    User user = usersById.get(
                            membership.getUserId()
                    );

                    if (user == null) {
                        throw new IllegalStateException(
                                "Utente associato all'iscrizione non trovato"
                        );
                    }

                    Member member = new Member();

                    member.setUserId(user.getId());
                    member.setUsername(user.getUsername());
                    member.setName(user.getName());
                    member.setSurname(user.getSurname());

                    member.setJoinedAt(
                            membership.getJoinedAt()
                                    .atOffset(ZoneOffset.UTC)
                    );

                    member.setRole(
                            Member.RoleEnum.fromValue(membership.getRole())
                    );

                    return member;
                })
                .toList();

        MemberPage response = new MemberPage();

        response.setContent(members);
        response.setPage(memberships.getNumber());
        response.setSize(memberships.getSize());
        response.setLast(memberships.isLast());
        response.setTotalElements(
                memberships.getTotalElements()
        );
        response.setTotalPages(
                memberships.getTotalPages()
        );

        return response;
    }
}