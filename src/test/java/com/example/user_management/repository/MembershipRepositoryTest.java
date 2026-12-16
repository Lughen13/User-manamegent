package com.example.user_management.repository;

import com.example.user_management.entities.Membership;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@DataJpaTest
class MembershipRepositoryTest {

    @Autowired
    private MembershipRepository membershipRepository;

    @Test
    void saveMembership_shouldPersistMembership() {

        // ARRANGE
        Membership membership = new Membership();

        membership.setUserId(1L);
        membership.setCommunityId(5L);
        membership.setJoinedAt(LocalDateTime.now());
        membership.setRole("MEMBER");

        // ACT
        Membership saved =
                membershipRepository.saveAndFlush(membership);

        // ASSERT
        assertNotNull(saved.getId());

        assertTrue(
                membershipRepository.existsByUserIdAndCommunityId(
                        1L, 5L
                )
        );

        assertEquals("MEMBER", saved.getRole());
    }

    @Test
    void findByUserId_shouldReturnUserMemberships() {

        // ARRANGE
        Membership membership1 = new Membership();
        membership1.setUserId(1L);
        membership1.setCommunityId(5L);
        membership1.setJoinedAt(LocalDateTime.now());
        membership1.setRole("MEMBER");

        Membership membership2 = new Membership();
        membership2.setUserId(1L);
        membership2.setCommunityId(8L);
        membership2.setJoinedAt(LocalDateTime.now());
        membership2.setRole("MEMBER");

        Membership membership3 = new Membership();
        membership3.setUserId(2L);
        membership3.setCommunityId(9L);
        membership3.setJoinedAt(LocalDateTime.now());
        membership3.setRole("MEMBER");

        membershipRepository.saveAndFlush(membership1);
        membershipRepository.saveAndFlush(membership2);
        membershipRepository.saveAndFlush(membership3);

        // ACT
        List<Membership> result =
                membershipRepository.findByUserId(1L);

        // ASSERT
        assertEquals(2, result.size());

        assertTrue(result.stream()
                .anyMatch(m -> m.getCommunityId().equals(5L)));

        assertTrue(result.stream()
                .anyMatch(m -> m.getCommunityId().equals(8L)));

        assertTrue(result.stream()
                .allMatch(m -> m.getUserId().equals(1L)));
    }

    @Test
    void findByCommunityId_shouldReturnCommunityMembers() {

        // ARRANGE
        Membership membership1 = new Membership();
        membership1.setUserId(1L);
        membership1.setCommunityId(5L);
        membership1.setJoinedAt(LocalDateTime.now());
        membership1.setRole("MEMBER");

        Membership membership2 = new Membership();
        membership2.setUserId(2L);
        membership2.setCommunityId(5L);
        membership2.setJoinedAt(LocalDateTime.now());
        membership2.setRole("MODERATOR");

        Membership membership3 = new Membership();
        membership3.setUserId(3L);
        membership3.setCommunityId(8L);
        membership3.setJoinedAt(LocalDateTime.now());
        membership3.setRole("MEMBER");

        membershipRepository.saveAndFlush(membership1);
        membershipRepository.saveAndFlush(membership2);
        membershipRepository.saveAndFlush(membership3);

        // ACT
        List<Membership> result =
                membershipRepository.findByCommunityId(5L);

        // ASSERT
        assertEquals(2, result.size());

        assertTrue(result.stream()
                .anyMatch(m -> m.getUserId().equals(1L)));

        assertTrue(result.stream()
                .anyMatch(m -> m.getUserId().equals(2L)));

        assertTrue(result.stream()
                .allMatch(m -> m.getCommunityId().equals(5L)));
    }
    @Test
    @Transactional
    void deleteMembership_shouldRemoveExistingMembership() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        Membership membership = new Membership();
        membership.setUserId(userId);
        membership.setCommunityId(communityId);
        membership.setJoinedAt(LocalDateTime.now());
        membership.setRole("MEMBER");

        membershipRepository.saveAndFlush(membership);

        assertTrue(
                membershipRepository.existsByUserIdAndCommunityId(
                        userId, communityId
                )
        );

        // ACT
        long deleted =
                membershipRepository.deleteByUserIdAndCommunityId(
                        userId, communityId
                );

        membershipRepository.flush();

        // ASSERT
        assertEquals(1L, deleted);

        assertFalse(
                membershipRepository.existsByUserIdAndCommunityId(
                        userId, communityId
                )
        );
    }

    @Test
    void saveMembership_shouldFail_whenMembershipAlreadyExists() {

        // ARRANGE
        Membership membership1 = new Membership();
        membership1.setUserId(1L);
        membership1.setCommunityId(5L);
        membership1.setJoinedAt(LocalDateTime.now());
        membership1.setRole("MEMBER");

        Membership membership2 = new Membership();
        membership2.setUserId(1L);
        membership2.setCommunityId(5L);
        membership2.setJoinedAt(LocalDateTime.now());
        membership2.setRole("MEMBER");

        // Salviamo la prima iscrizione
        membershipRepository.saveAndFlush(membership1);

        // ACT + ASSERT
        assertThrows(
                DataIntegrityViolationException.class,
                () -> membershipRepository.saveAndFlush(membership2)
        );
    }

    @Test
    void findByCommunityId_shouldReturnPaginatedMembers() {

        // ARRANGE
        Long communityId = 5L;

        for (long userId = 1; userId <= 5; userId++) {

            Membership membership = new Membership();

            membership.setUserId(userId);
            membership.setCommunityId(communityId);
            membership.setJoinedAt(LocalDateTime.now());
            membership.setRole("MEMBER");

            membershipRepository.save(membership);
        }

        // Aggiungiamo un'iscrizione a un'altra community
        Membership otherMembership = new Membership();
        otherMembership.setUserId(10L);
        otherMembership.setCommunityId(8L);
        otherMembership.setJoinedAt(LocalDateTime.now());
        otherMembership.setRole("MEMBER");

        membershipRepository.save(otherMembership);
        membershipRepository.flush();

        // ACT
        Page<Membership> result =
                membershipRepository.findByCommunityId(
                        communityId,
                        PageRequest.of(0, 2)
                );

        // ASSERT
        assertEquals(2, result.getContent().size());
        assertEquals(5, result.getTotalElements());
        assertEquals(3, result.getTotalPages());
        assertEquals(0, result.getNumber());
        assertFalse(result.isLast());

        assertTrue(result.getContent().stream()
                .allMatch(m -> m.getCommunityId().equals(communityId)));
    }
}