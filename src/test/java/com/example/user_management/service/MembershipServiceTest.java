package com.example.user_management.service;

import com.example.user_management.entities.Membership;
import com.example.user_management.entities.User;

import com.example.user_management.exception.CommunityNotFoundException;
import com.example.user_management.exception.DuplicateMembershipException;

import com.example.user_management.model.MemberPage;

import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.CommunityRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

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


    // ==========================================
    // TEST 1 - ISCRIZIONE CORRETTA
    // ==========================================

    @Test
    void joinCommunity_shouldCreateMembership_whenDataIsValid() {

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

        Membership result =
                membershipService.joinCommunity(userId, communityId);

        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals(communityId, result.getCommunityId());
        assertEquals("MEMBER", result.getRole());
        assertNotNull(result.getJoinedAt());

        verify(membershipRepository)
                .save(any(Membership.class));
    }


    // ==========================================
    // TEST 2 - UTENTE INESISTENTE
    // ==========================================

    @Test
    void joinCommunity_shouldThrowException_whenUserDoesNotExist() {

        Long userId = 99L;
        Long communityId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> membershipService.joinCommunity(userId, communityId)
        );

        assertEquals(
                "Utente non trovato",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);

        verifyNoInteractions(communityRepository);
        verifyNoInteractions(membershipRepository);
    }


    // ==========================================
    // TEST 3 - COMMUNITY INESISTENTE
    // ==========================================

    @Test
    void joinCommunity_shouldThrowException_whenCommunityDoesNotExist() {

        Long userId = 1L;
        Long communityId = 99L;

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(communityRepository.existsById(communityId))
                .thenReturn(false);

        CommunityNotFoundException exception = assertThrows(
                CommunityNotFoundException.class,
                () -> membershipService.joinCommunity(userId, communityId)
        );

        assertEquals(
                "Community non trovata",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);

        verify(communityRepository).existsById(communityId);

        verifyNoInteractions(membershipRepository);
    }


    // ==========================================
    // TEST 4 - ISCRIZIONE DUPLICATA
    // ==========================================

    @Test
    void joinCommunity_shouldThrowException_whenAlreadyMember() {

        Long userId = 1L;
        Long communityId = 5L;

        when(userRepository.existsById(userId))
                .thenReturn(true);

        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        when(membershipRepository.existsByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(true);

        DuplicateMembershipException exception = assertThrows(
                DuplicateMembershipException.class,
                () -> membershipService.joinCommunity(userId, communityId)
        );

        assertEquals(
                "Utente già iscritto alla community",
                exception.getMessage()
        );

        verify(userRepository).existsById(userId);

        verify(communityRepository).existsById(communityId);

        verify(membershipRepository)
                .existsByUserIdAndCommunityId(userId, communityId);

        verify(membershipRepository, never())
                .save(any(Membership.class));
    }


    // ==========================================
    // TEST 5 - ABBANDONO RIUSCITO
    // ==========================================

    @Test
    void leaveCommunity_shouldReturnTrue_whenMembershipExists() {

        Long userId = 1L;
        Long communityId = 5L;

        when(membershipRepository.deleteByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(1L);

        boolean result =
                membershipService.leaveCommunity(userId, communityId);

        assertTrue(result);

        verify(membershipRepository)
                .deleteByUserIdAndCommunityId(userId, communityId);
    }


    // ==========================================
    // TEST 6 - ABBANDONO SENZA ISCRIZIONE
    // ==========================================

    @Test
    void leaveCommunity_shouldReturnFalse_whenMembershipDoesNotExist() {

        Long userId = 1L;
        Long communityId = 99L;

        when(membershipRepository.deleteByUserIdAndCommunityId(
                userId, communityId))
                .thenReturn(0L);

        boolean result =
                membershipService.leaveCommunity(userId, communityId);

        assertFalse(result);

        verify(membershipRepository)
                .deleteByUserIdAndCommunityId(userId, communityId);
    }


    // ==========================================
    // TEST 7 - ELENCO MEMBRI
    // ==========================================

    @Test
    void getMembers_shouldReturnMemberships() {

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

        List<Membership> result =
                membershipService.getMembers(communityId);

        assertEquals(2, result.size());

        assertEquals(10L, result.get(0).getUserId());
        assertEquals(20L, result.get(1).getUserId());

        verify(membershipRepository)
                .findByCommunityId(communityId);
    }


    // ==========================================
    // TEST 8 - ISCRIZIONI DI UN UTENTE
    // ==========================================

    @Test
    void getUserMemberships_shouldReturnMemberships() {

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

        List<Membership> result =
                membershipService.getUserMemberships(userId);

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(5L, result.get(0).getCommunityId());
        assertEquals(8L, result.get(1).getCommunityId());

        verify(membershipRepository)
                .findByUserId(userId);
    }


    // ==========================================
    // TEST 9 - PAGINAZIONE CORRETTA
    // ==========================================

    @Test
    void getMembersPaged_shouldReturnRequestedPage() {

        Long communityId = 5L;

        Membership membership = new Membership();
        membership.setId(1L);
        membership.setUserId(10L);
        membership.setCommunityId(communityId);
        membership.setRole("MEMBER");

        Pageable pageable = PageRequest.of(0, 20);

        Page<Membership> expectedPage = new PageImpl<>(
                List.of(membership),
                pageable,
                1
        );

        when(membershipRepository.findByCommunityId(
                eq(communityId),
                eq(pageable)))
                .thenReturn(expectedPage);

        Page<Membership> result =
                membershipService.getMembersPaged(
                        communityId, 0, 20
                );

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getNumber());
        assertEquals(20, result.getSize());
        assertTrue(result.isLast());

        verify(membershipRepository)
                .findByCommunityId(communityId, pageable);
    }


    // ==========================================
    // TEST 10 - PAGINA NEGATIVA
    // ==========================================

    @Test
    void getMembersPaged_shouldThrowException_whenPageIsNegative() {

        Long communityId = 5L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> membershipService.getMembersPaged(
                        communityId, -1, 20
                )
        );

        assertEquals(
                "Il numero di pagina non può essere negativo",
                exception.getMessage()
        );

        verifyNoInteractions(membershipRepository);
    }


    // ==========================================
    // TEST 11 - DIMENSIONE PAGINA NON VALIDA
    // ESEGUITO DUE VOLTE
    // ==========================================

    @ParameterizedTest
    @ValueSource(ints = {0, 101})
    void getMembersPaged_shouldThrowException_whenSizeIsInvalid(int size) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> membershipService.getMembersPaged(5L, 0, size)
        );

        assertEquals(
                "La dimensione della pagina deve essere tra 1 e 100",
                exception.getMessage()
        );

        verifyNoInteractions(membershipRepository);
    }


    // ==========================================
    // TEST 12 - CONVERSIONE IN MEMBERPAGE
    // ==========================================

    @Test
    void getMembersPage_shouldReturnMembersWithUserDetails() {

        Long communityId = 5L;
        Long userId = 1L;

        Membership membership = new Membership();
        membership.setUserId(userId);
        membership.setCommunityId(communityId);
        membership.setRole("MEMBER");
        membership.setJoinedAt(
                LocalDateTime.of(2026, 12, 10, 17, 41)
        );

        User user = new User();
        user.setId(userId);
        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");

        Page<Membership> membershipPage = new PageImpl<>(
                List.of(membership),
                PageRequest.of(0, 20),
                1
        );

        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        when(membershipRepository.findByCommunityId(
                eq(communityId),
                any(PageRequest.class)))
                .thenReturn(membershipPage);

        when(userRepository.findAllById(any()))
                .thenReturn(List.of(user));

        MemberPage result =
                membershipService.getMembersPage(
                        communityId, 0, 20
                );

        assertNotNull(result);

        assertEquals(1, result.getContent().size());

        assertEquals(
                "LucaLoi",
                result.getContent().get(0).getUsername()
        );

        assertEquals(
                "Luca",
                result.getContent().get(0).getName()
        );

        assertEquals(
                "MEMBER",
                result.getContent().get(0).getRole().toString()
        );

        assertEquals(0, result.getPage());
        assertEquals(20, result.getSize());
        assertEquals(1L, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.getLast());

        verify(userRepository)
                .findAllById(any());
    }
}