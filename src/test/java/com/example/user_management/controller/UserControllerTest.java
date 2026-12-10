package com.example.user_management.controller;

import java.util.List;
import com.example.user_management.entities.User;
import com.example.user_management.service.UserService;
import org.springframework.http.MediaType;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.example.user_management.exception.DuplicateUserException;
import com.example.user_management.exception.GlobalExceptionHandler;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {

    private MockMvc mockMvc;
    private UserService userService;

    @BeforeEach
    void setUp() {

        userService = mock(UserService.class);

        UserController controller =
                new UserController(userService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getUserById_shouldReturn200_whenUserExists()
            throws Exception {

        // ARRANGE
        User user = new User();

        user.setId(1L);
        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca.test@example.com");

        when(userService.getUserById(1L))
                .thenReturn(user);

        // ACT + ASSERT
        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.username").value("LucaLoi"))
                .andExpect(jsonPath("$.name").value("Luca"))
                .andExpect(jsonPath("$.surname").value("Loi"));

        verify(userService).getUserById(1L);
    }

    @Test
    void getUserById_shouldReturn404_whenUserDoesNotExist()
            throws Exception {

        // ARRANGE
        Long userId = 99L;

        when(userService.getUserById(userId))
                .thenReturn(null);

        // ACT + ASSERT
        mockMvc.perform(get("/users/99"))
                .andExpect(status().isNotFound());

        verify(userService).getUserById(userId);
    }

    @Test
    void createUser_shouldReturn201_whenDataIsValid()
            throws Exception {

        // ARRANGE
        User savedUser = new User();

        savedUser.setId(1L);
        savedUser.setUsername("LucaLoi");
        savedUser.setName("Luca");
        savedUser.setSurname("Loi");
        savedUser.setEmail("luca.test@example.com");

        when(userService.createUser(any(User.class)))
                .thenReturn(savedUser);

        String requestJson = """
            {
                "username": "LucaLoi",
                "name": "Luca",
                "surname": "Loi",
                "email": "luca.test@example.com",
                "password": "Test12345!"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.username").value("LucaLoi"))
                .andExpect(jsonPath("$.name").value("Luca"))
                .andExpect(jsonPath("$.email")
                        .value("luca.test@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // Verifichiamo i dati ricevuti dal Service
        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userService).createUser(captor.capture());

        assertEquals(
                "LucaLoi",
                captor.getValue().getUsername()
        );
    }

    @Test
    void createUser_shouldReturn400_whenUsernameIsTooShort()
            throws Exception {

        // ARRANGE
        String requestJson = """
            {
                "username": "Lu",
                "name": "Luca",
                "surname": "Loi",
                "email": "luca.test@example.com",
                "password": "Test12345!"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        // Il Service non deve essere chiamato
        verify(userService, never())
                .createUser(any(User.class));
    }

    @Test
    void createUser_shouldReturn409_whenUsernameAlreadyExists()
            throws Exception {

        // ARRANGE
        String requestJson = """
            {
                "username": "LucaLoi",
                "name": "Luca",
                "surname": "Loi",
                "email": "luca.test@example.com",
                "password": "Test12345!"
            }
            """;

        when(userService.createUser(any(User.class)))
                .thenThrow(new DuplicateUserException(
                        "Username già utilizzato"
                ));

        // ACT + ASSERT
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Username già utilizzato"));

        verify(userService).createUser(any(User.class));
    }

    @Test
    void updateUser_shouldReturn200_whenUserExists()
            throws Exception {

        // ARRANGE
        User updatedUser = new User();
        updatedUser.setId(1L);
        updatedUser.setUsername("LucaLoi");
        updatedUser.setName("Luca");
        updatedUser.setSurname("Loi");
        updatedUser.setEmail("nuova@example.com");
        updatedUser.setBio("Nuova biografia");

        when(userService.updateUser(eq(1L), any(User.class)))
                .thenReturn(updatedUser);

        String requestJson = """
            {
                "username": "LucaLoi",
                "name": "Luca",
                "surname": "Loi",
                "email": "nuova@example.com",
                "bio": "Nuova biografia"
            }
            """;

        // ACT + ASSERT
        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.username").value("LucaLoi"))
                .andExpect(jsonPath("$.email").value("nuova@example.com"));

        verify(userService).updateUser(eq(1L), any(User.class));
    }

    @Test
    void updateUser_shouldReturn404_whenUserDoesNotExist()
            throws Exception {

        // ARRANGE
        Long userId = 99L;

        String requestJson = """
            {
                "username": "LucaLoi",
                "name": "Luca",
                "surname": "Loi",
                "email": "luca.test@example.com",
                "bio": "Nuova biografia"
            }
            """;

        when(userService.updateUser(eq(userId), any(User.class)))
                .thenReturn(null);

        // ACT + ASSERT
        mockMvc.perform(put("/users/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound());

        verify(userService)
                .updateUser(eq(userId), any(User.class));
    }

    @Test
    void deleteUser_shouldReturn204_whenUserExists()
            throws Exception {

        // ARRANGE
        Long userId = 1L;

        when(userService.deleteUser(userId))
                .thenReturn(true);

        // ACT + ASSERT
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).deleteUser(userId);
    }

    @Test
    void deleteUser_shouldReturn404_whenUserDoesNotExist()
            throws Exception {

        // ARRANGE
        Long userId = 99L;

        when(userService.deleteUser(userId))
                .thenReturn(false);

        // ACT + ASSERT
        mockMvc.perform(delete("/users/99"))
                .andExpect(status().isNotFound());

        verify(userService).deleteUser(userId);
    }

    @Test
    void searchUsers_shouldReturnUsers_whenNameMatches()
            throws Exception {

        // ARRANGE
        User user = new User();
        user.setId(1L);
        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca@example.com");

        when(userService.searchUsers(null, "Lu", null))
                .thenReturn(List.of(user));

        // ACT + ASSERT
        mockMvc.perform(get("/users/search")
                        .param("name", "Lu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username")
                        .value("LucaLoi"))
                .andExpect(jsonPath("$[0].name")
                        .value("Luca"))
                .andExpect(jsonPath("$[0].password")
                        .doesNotExist());

        verify(userService).searchUsers(null, "Lu", null);
    }

    @Test
    void searchUsers_shouldReturnUsers_whenEmailMatches()
            throws Exception {

        // ARRANGE
        User user = new User();
        user.setId(1L);
        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca@example.com");

        when(userService.searchUsers("luca@example.com", null, null))
                .thenReturn(List.of(user));

        // ACT + ASSERT
        mockMvc.perform(get("/users/search")
                        .param("email", "luca@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username")
                        .value("LucaLoi"))
                .andExpect(jsonPath("$[0].email")
                        .value("luca@example.com"))
                .andExpect(jsonPath("$[0].password")
                        .doesNotExist());

        verify(userService)
                .searchUsers("luca@example.com", null, null);
    }

    @Test
    void searchUsers_shouldReturnActiveUsers()
            throws Exception {

        // ARRANGE
        User user = new User();
        user.setId(1L);
        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca@example.com");
        user.setActive(true);

        when(userService.searchUsers(null, null, true))
                .thenReturn(List.of(user));

        // ACT + ASSERT
        mockMvc.perform(get("/users/search")
                        .param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username")
                        .value("LucaLoi"))
                .andExpect(jsonPath("$[0].active")
                        .value(true))
                .andExpect(jsonPath("$[0].password")
                        .doesNotExist());

        verify(userService)
                .searchUsers(null, null, true);
    }

    @Test
    void searchUsers_shouldReturnAllUsers_whenNoFilters() throws Exception {

        // ARRANGE
        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("LucaLoi");
        user1.setName("Luca");

        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("MarioRossi");
        user2.setName("Mario");

        when(userService.searchUsers(null, null, null))
                .thenReturn(List.of(user1, user2));

        // ACT + ASSERT
        mockMvc.perform(get("/users/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").value("LucaLoi"))
                .andExpect(jsonPath("$[1].username").value("MarioRossi"));

        verify(userService).searchUsers(null, null, null);
    }

    @Test
    void searchUsers_shouldReturnEmptyList_whenNoUsersMatch()
            throws Exception {

        // ARRANGE
        when(userService.searchUsers(null, "NomeInesistente", null))
                .thenReturn(List.of());

        // ACT + ASSERT
        mockMvc.perform(get("/users/search")
                        .param("name", "NomeInesistente"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(userService)
                .searchUsers(null, "NomeInesistente", null);
    }

}