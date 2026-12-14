package com.example.user_management.service;

import com.example.user_management.entities.Community;
import com.example.user_management.repository.CommunityRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.LocalDateTime;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import com.example.user_management.exception.CommunityNotEmptyException;
import com.example.user_management.repository.MembershipRepository;
import com.example.user_management.repository.PostRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommunityServiceTest {

    @Mock
    private MembershipRepository membershipRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private CommunityRepository communityRepository;

    @InjectMocks
    private CommunityService communityService;

    @Test
    void getCommunityById_shouldReturnCommunity_whenExists() {

        // ARRANGE
        Community community = new Community();
        community.setId(1L);
        community.setName("Java");
        community.setDescription("Community dedicata a Java");

        when(communityRepository.findById(1L))
                .thenReturn(Optional.of(community));

        // ACT
        Community result = communityService.getCommunityById(1L);

        // ASSERT
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Java", result.getName());

        verify(communityRepository).findById(1L);
    }

    @Test
    void getCommunityById_shouldReturnNull_whenNotExists() {

        // ARRANGE
        when(communityRepository.findById(99L))
                .thenReturn(Optional.empty());

        // ACT
        Community result = communityService.getCommunityById(99L);

        // ASSERT
        assertNull(result);

        verify(communityRepository).findById(99L);
    }

    @Test
    void updateCommunity_shouldUpdateDescription_whenCommunityExists() {

        // ARRANGE
        Long communityId = 1L;

        Community existingCommunity = new Community();
        existingCommunity.setId(communityId);
        existingCommunity.setName("Java");
        existingCommunity.setDescription("Vecchia descrizione");

        LocalDateTime createdAt =
                LocalDateTime.of(2026, 12, 11, 10, 0);

        existingCommunity.setCreatedAt(createdAt);

        when(communityRepository.findById(communityId))
                .thenReturn(Optional.of(existingCommunity));

        when(communityRepository.save(any(Community.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        Community result = communityService.updateCommunity(
                communityId,
                "Nuova descrizione della community"
        );

        // ASSERT
        assertNotNull(result);

        assertEquals(
                "Nuova descrizione della community",
                result.getDescription()
        );

        assertEquals("Java", result.getName());
        assertEquals(createdAt, result.getCreatedAt());

        verify(communityRepository).findById(communityId);
        verify(communityRepository).save(existingCommunity);
    }

    @Test
    void deleteCommunity_shouldThrowException_whenMembersExist() {

        // ARRANGE
        Long communityId = 1L;

        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        when(membershipRepository.existsByCommunityId(communityId))
                .thenReturn(true);

        // ACT + ASSERT
        CommunityNotEmptyException exception = assertThrows(
                CommunityNotEmptyException.class,
                () -> communityService.deleteCommunity(communityId)
        );

        assertEquals(
                "Impossibile eliminare una community con iscritti",
                exception.getMessage()
        );

        verify(communityRepository, never())
                .deleteById(anyLong());

        verifyNoInteractions(postRepository);
    }

    @Test
    void deleteCommunity_shouldThrowException_whenPostsExist() {

        // ARRANGE
        Long communityId = 1L;

        when(communityRepository.existsById(communityId))
                .thenReturn(true);

        when(membershipRepository.existsByCommunityId(communityId))
                .thenReturn(false);

        when(postRepository.existsByCommunityId(communityId))
                .thenReturn(true);

        // ACT + ASSERT
        CommunityNotEmptyException exception = assertThrows(
                CommunityNotEmptyException.class,
                () -> communityService.deleteCommunity(communityId)
        );

        assertEquals(
                "Impossibile eliminare una community con post",
                exception.getMessage()
        );

        verify(communityRepository, never())
                .deleteById(anyLong());
    }


}