package com.example.user_management.controller;

import com.example.user_management.entities.Community;
import com.example.user_management.service.CommunityService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import com.example.user_management.exception.GlobalExceptionHandler;
import com.example.user_management.exception.CommunityNotEmptyException;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class CommunityControllerTest {

    private MockMvc mockMvc;
    private CommunityService communityService;

    @BeforeEach
    void setUp() {

        communityService = mock(CommunityService.class);

        CommunityController controller =
                new CommunityController(communityService);

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }
    @Test
    void updateCommunity_shouldReturn200_whenCommunityExists()
            throws Exception {

        // ARRANGE
        Long communityId = 1L;

        Community updatedCommunity = new Community();
        updatedCommunity.setId(communityId);
        updatedCommunity.setName("Java");
        updatedCommunity.setDescription(
                "Community aggiornata"
        );
        updatedCommunity.setCreatedAt(
                LocalDateTime.of(2026, 12, 11, 10, 0)
        );

        when(communityService.updateCommunity(
                communityId,
                "Community aggiornata"
        )).thenReturn(updatedCommunity);

        String requestJson = """
                {
                    "description": "Community aggiornata"
                }
                """;

        // ACT + ASSERT
        mockMvc.perform(put("/communities/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.description")
                        .value("Community aggiornata"));

        verify(communityService).updateCommunity(
                communityId,
                "Community aggiornata"
        );
    }

    // ==========================================
    // TEST 2 - HTTP 404
    // ==========================================

    @Test
    void updateCommunity_shouldReturn404_whenCommunityDoesNotExist()
            throws Exception {

        // ARRANGE
        Long communityId = 99L;

        when(communityService.updateCommunity(
                communityId,
                "Nuova descrizione"
        )).thenReturn(null);

        String requestJson = """
                {
                    "description": "Nuova descrizione"
                }
                """;

        // ACT + ASSERT
        mockMvc.perform(put("/communities/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound());

        verify(communityService).updateCommunity(
                communityId,
                "Nuova descrizione"
        );
    }

    @Test
    void updateCommunity_shouldReturn400_whenDescriptionIsBlank()
            throws Exception {

        String requestJson = """
            {
                "description": ""
            }
            """;

        mockMvc.perform(put("/communities/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(communityService, never())
                .updateCommunity(anyLong(), anyString());
    }

    @Test
    void deleteCommunity_shouldReturn204_whenCommunityExists()
            throws Exception {

        when(communityService.deleteCommunity(1L))
                .thenReturn(true);

        mockMvc.perform(delete("/communities/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(communityService).deleteCommunity(1L);
    }

    @Test
    void deleteCommunity_shouldReturn404_whenCommunityDoesNotExist()
            throws Exception {

        when(communityService.deleteCommunity(99L))
                .thenReturn(false);

        mockMvc.perform(delete("/communities/99"))
                .andExpect(status().isNotFound());

        verify(communityService).deleteCommunity(99L);
    }

    @Test
    void deleteCommunity_shouldReturn409_whenCommunityHasMembers()
            throws Exception {

        // ARRANGE
        Long communityId = 1L;

        doThrow(new CommunityNotEmptyException(
                "Impossibile eliminare una community con iscritti"
        )).when(communityService).deleteCommunity(communityId);

        // ACT + ASSERT
        mockMvc.perform(delete("/communities/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Impossibile eliminare una community con iscritti"));

        verify(communityService).deleteCommunity(communityId);
    }
}