package com.example.user_management.service;

import com.example.user_management.entities.Membership;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MembershipServiceTest {

    @Mock
    private MembershipRepository membershipRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CommunityRepository communityRepository;

    @InjectMocks
    private MembershipService membershipService;

    @Test
    void joinCommunity_shouldCreateMembership_whenDataIsValid() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        when(membershipRepository.existsByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(false);

        when(membershipRepository.save(any(Membership.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Membership result =
                membershipService.joinCommunity(userId, communityId);

        // ASSERT
        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals(communityId, result.getCommunityId());
        assertEquals("MEMBER", result.getRole());
        assertNotNull(result.getJoinedAt());

        verify(membershipRepository)
                .save(any(Membership.class));
    }

    @Test
    void joinCommunity_shouldThrowException_whenUserDoesNotExist() {

        // ARRANGE
        Long userId = 99L;
        Long communityId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> membershipService.joinCommunity(userId, communityId)
        );

        assertEquals("Utente non trovato", exception.getMessage());

        verify(userRepository).existsById(userId);

        // Non deve controllare la community
        verifyNoInteractions(communityRepository);

        // Non deve creare alcuna iscrizione
        verifyNoInteractions(membershipRepository);
    }

    @Test
    void joinCommunity_shouldThrowException_whenCommunityDoesNotExist() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 99L;

        // L'utente esiste
        when(userRepository.existsById(userId))
                .thenReturn(true);

        // La community non esiste
        when(communityRepository.existsById(communityId))
                .thenReturn(false);

        // ACT + ASSERT
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> membershipService.joinCommunity(userId, communityId)
        );

        assertEquals(
                "Community non trovata",
                exception.getMessage()
        );

        // Verifichiamo i controlli eseguiti
        verify(userRepository).existsById(userId);

        verify(communityRepository).existsById(communityId);

        // Nessuna iscrizione deve essere creata
        verifyNoInteractions(membershipRepository);
    }

    @Test
    void joinCommunity_shouldThrowException_whenAlreadyMember() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        // L'utente esiste
        when(userRepository.existsById(userId))
                .thenReturn(true);

        // La community esiste
        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        // L'utente è già iscritto
        when(membershipRepository.existsByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(true);

        // ACT + ASSERT
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> membershipService.joinCommunity(userId, communityId)
        );

        assertEquals(
                "Utente già iscritto alla community",
                exception.getMessage()
        );

        // Verifichiamo i controlli eseguiti
        verify(userRepository).existsById(userId);

        verify(communityRepository).existsById(communityId);

        verify(membershipRepository)
                .existsByUserIdAndCommunityId(userId, communityId);

        // Nessuna nuova iscrizione deve essere salvata
        verify(membershipRepository, never())
                .save(any(Membership.class));
    }

    @Test
    void leaveCommunity_shouldReturnTrue_whenMembershipExists() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        when(membershipRepository.deleteByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(1L);

        // ACT
        boolean result =
                membershipService.leaveCommunity(userId, communityId);

        // ASSERT
        assertTrue(result);

        verify(membershipRepository)
                .deleteByUserIdAndCommunityId(userId, communityId);
    }

    @Test
    void leaveCommunity_shouldReturnFalse_whenMembershipDoesNotExist() {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 99L;

        when(membershipRepository.deleteByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(0L);

        // ACT
        boolean result =
                membershipService.leaveCommunity(userId, communityId);

        // ASSERT
        assertFalse(result);

        verify(membershipRepository)
                .deleteByUserIdAndCommunityId(userId, communityId);
    }

    @Test
    void getMembers_shouldReturnMemberships() {

        // ARRANGE
        Long communityId = 5L;

        Membership membership1 = new Membership();
        membership1.setId(1L);
        membership1.setUserId(10L);
        membership1.setCommunityId(communityId);
        membership1.setRole("MEMBER");

        Membership membership2 = new Membership();
        membership2.setId(2L);
        membership2.setUserId(20L);
        membership2.setCommunityId(communityId);
        membership2.setRole("MODERATOR");

        when(membershipRepository.findByCommunityId(communityId))
                .thenReturn(List.of(membership1, membership2));

        // ACT
        List<Membership> result =
                membershipService.getMembers(communityId);

        // ASSERT
        assertEquals(2, result.size());

        assertEquals(10L, result.get(0).getUserId());
        assertEquals(20L, result.get(1).getUserId());

        verify(membershipRepository).findByCommunityId(communityId);
    }

    @Test
    void getUserMemberships_shouldReturnMemberships() {

        // ARRANGE
        Long userId = 1L;

        Membership membership1 = new Membership();
        membership1.setId(10L);
        membership1.setUserId(userId);
        membership1.setCommunityId(5L);
        membership1.setRole("MEMBER");

        Membership membership2 = new Membership();
        membership2.setId(20L);
        membership2.setUserId(userId);
        membership2.setCommunityId(8L);
        membership2.setRole("MODERATOR");

        when(membershipRepository.findByUserId(userId))
                .thenReturn(List.of(membership1, membership2));

        // ACT
        List<Membership> result =
                membershipService.getUserMemberships(userId);

        // ASSERT
        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(5L, result.get(0).getCommunityId());
        assertEquals(8L, result.get(1).getCommunityId());

        verify(membershipRepository).findByUserId(userId);
    }

}