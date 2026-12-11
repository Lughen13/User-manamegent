package com.example.user_management.controller;

import com.example.user_management.exception.CommunityNotFoundException;
import com.example.user_management.exception.GlobalExceptionHandler;
import com.example.user_management.exception.InvalidPaginationException;
import com.example.user_management.model.MemberPage;
import com.example.user_management.service.MembershipService;
import com.example.user_management.exception.CommunityNotFoundException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.example.user_management.exception.DuplicateMembershipException;
import org.springframework.http.MediaType;
import com.example.user_management.model.Member;
import java.time.OffsetDateTime;
import java.util.List;
import com.example.user_management.entities.Membership;
import org.springframework.http.MediaType;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MembershipControllerTest {

    private MockMvc mockMvc;
    private MembershipService membershipService;

    @BeforeEach
    void setUp() {

        membershipService = mock(MembershipService.class);

        MembershipController controller =
                new MembershipController(membershipService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getMembers_shouldReturn200_whenCommunityExists()
            throws Exception {

        // ARRANGE
        MemberPage memberPage = new MemberPage();

        memberPage.setPage(0);
        memberPage.setSize(20);
        memberPage.setLast(true);
        memberPage.setTotalElements(0L);
        memberPage.setTotalPages(0);
        memberPage.setContent(java.util.List.of());

        when(membershipService.getMembersPage(5L, 0, 20))
                .thenReturn(memberPage);

        // ACT + ASSERT
        mockMvc.perform(get("/communities/5/members")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.content").isArray());

        verify(membershipService)
                .getMembersPage(5L, 0, 20);
    }

    @Test
    void getMembers_shouldReturn400_whenPageIsNegative()
            throws Exception {

        // ARRANGE
        when(membershipService.getMembersPage(5L, -1, 20))
                .thenThrow(new InvalidPaginationException(
                        "Il numero di pagina non può essere negativo"
                ));

        // ACT + ASSERT
        mockMvc.perform(get("/communities/5/members")
                        .param("page", "-1")
                        .param("size", "20"))
                .andExpect(status().isBadRequest());

        verify(membershipService)
                .getMembersPage(5L, -1, 20);
    }

    @Test
    void getMembers_shouldReturn404_whenCommunityDoesNotExist()
            throws Exception {

        // ARRANGE
        when(membershipService.getMembersPage(99L, 0, 20))
                .thenThrow(new CommunityNotFoundException(
                        "Community non trovata"
                ));

        // ACT + ASSERT
        mockMvc.perform(get("/communities/99/members")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isNotFound());

        verify(membershipService)
                .getMembersPage(99L, 0, 20);
    }

    @Test
    void getMembers_shouldReturn200_withMembers()
            throws Exception {

        // ARRANGE
        Member member = new Member();

        member.setUserId(1L);
        member.setUsername("LucaLoi");
        member.setName("Luca");
        member.setSurname("Loi");
        member.setRole(Member.RoleEnum.valueOf("MEMBER"));
        member.setJoinedAt(
                OffsetDateTime.parse("2026-12-10T17:41:00Z")
        );

        MemberPage memberPage = new MemberPage();

        memberPage.setContent(List.of(member));
        memberPage.setPage(0);
        memberPage.setSize(20);
        memberPage.setLast(true);
        memberPage.setTotalElements(1L);
        memberPage.setTotalPages(1);

        when(membershipService.getMembersPage(5L, 0, 20))
                .thenReturn(memberPage);

        // ACT + ASSERT
        mockMvc.perform(get("/communities/5/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value(1))
                .andExpect(jsonPath("$.content[0].username")
                        .value("LucaLoi"))
                .andExpect(jsonPath("$.content[0].role")
                        .value("MEMBER"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.last").value(true));

        verify(membershipService)
                .getMembersPage(5L, 0, 20);
    }

    @Test
    void joinCommunity_shouldReturn201_whenDataIsValid()
            throws Exception {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        Membership membership = new Membership();

        membership.setId(10L);
        membership.setUserId(userId);
        membership.setCommunityId(communityId);
        membership.setRole("MEMBER");
        membership.setJoinedAt(LocalDateTime.now());

        when(membershipService.joinCommunity(userId, communityId))
                .thenReturn(membership);

        String requestJson = """
            {
                "userId": 1
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/communities/5/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.communityId").value(5))
                .andExpect(jsonPath("$.role").value("MEMBER"));

        verify(membershipService)
                .joinCommunity(userId, communityId);
    }

    @Test
    void joinCommunity_shouldReturn409_whenAlreadyMember()
            throws Exception {

        // ARRANGE
        when(membershipService.joinCommunity(1L, 5L))
                .thenThrow(new DuplicateMembershipException(
                        "Utente già iscritto alla community"
                ));

        String requestJson = """
            {
                "userId": 1
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/communities/5/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Utente già iscritto alla community"));

        verify(membershipService).joinCommunity(1L, 5L);
    }

    @Test
    void joinCommunity_shouldReturn404_whenCommunityDoesNotExist()
            throws Exception {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 99L;

        when(membershipService.joinCommunity(userId, communityId))
                .thenThrow(new CommunityNotFoundException(
                        "Community non trovata"
                ));

        String requestJson = """
            {
                "userId": 1
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/communities/99/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Community non trovata"));

        verify(membershipService)
                .joinCommunity(userId, communityId);
    }

    @Test
    void joinCommunity_shouldReturn400_whenUserIdIsMissing()
            throws Exception {

        String requestJson = "{}";

        mockMvc.perform(post("/communities/5/join")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(membershipService, never())
                .joinCommunity(any(), any());
    }

    @Test
    void leaveCommunity_shouldReturn204_whenMembershipExists()
            throws Exception {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 5L;

        when(membershipService.leaveCommunity(userId, communityId))
                .thenReturn(true);

        // ACT + ASSERT
        mockMvc.perform(delete("/communities/5/leave")
                        .param("userId", "1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(membershipService)
                .leaveCommunity(userId, communityId);
    }

    @Test
    void leaveCommunity_shouldReturn404_whenMembershipDoesNotExist()
            throws Exception {

        // ARRANGE
        Long userId = 1L;
        Long communityId = 99L;

        when(membershipService.leaveCommunity(userId, communityId))
                .thenReturn(false);

        // ACT + ASSERT
        mockMvc.perform(delete("/communities/99/leave")
                        .param("userId", "1"))
                .andExpect(status().isNotFound());

        verify(membershipService)
                .leaveCommunity(userId, communityId);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void leaveCommunity_shouldReturn400_whenUserIdIsInvalid(String userId)
            throws Exception {

        mockMvc.perform(delete("/communities/5/leave")
                        .param("userId", userId))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(membershipService);
    }

    @Test
    void leaveCommunity_shouldReturn400_whenUserIdIsMissing()
            throws Exception {

        mockMvc.perform(delete("/communities/5/leave"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(membershipService);
    }
}