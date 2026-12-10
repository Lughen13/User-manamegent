package com.example.user_management.service;

import com.example.user_management.entities.User;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.repository.PostRepository;
import com.example.user_management.repository.CommunityRepository;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.user_management.exception.DuplicateUserException;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private CommunityRepository communityRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {

        // ARRANGE
        User user = new User();
        user.setId(1L);
        user.setUsername("LucaLoi");
        user.setName("Luca");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        // ACT
        User result = userService.getUserById(1L);

        // ASSERT
        assertNotNull(result);
        assertEquals("LucaLoi", result.getUsername());
        assertEquals("Luca", result.getName());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserById_shouldReturnNull_whenUserDoesNotExist() {

        // ARRANGE
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        // ACT
        User result = userService.getUserById(99L);

        // ASSERT
        assertNull(result);

        verify(userRepository).findById(99L);
    }

    @Test
    void createUser_shouldSaveUserWithEncodedPassword() {

        // ARRANGE
        User user = new User();

        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca.test@example.com");
        user.setPassword("Test12345!");

        when(userRepository.existsByUsername("LucaLoi"))
                .thenReturn(false);

        when(userRepository.existsByEmail("luca.test@example.com"))
                .thenReturn(false);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        User result = userService.createUser(user);

        // ASSERT
        assertNotNull(result);

        assertEquals("LucaLoi", result.getUsername());

        assertNotNull(result.getCreatedAt());

        assertNotEquals("Test12345!", result.getPassword());

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        assertTrue(
                encoder.matches("Test12345!", result.getPassword())
        );

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        assertEquals(
                "LucaLoi",
                captor.getValue().getUsername()
        );
    }

    @Test
    void createUser_shouldThrowException_whenUsernameAlreadyExists() {

        // ARRANGE
        User user = new User();

        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca.test@example.com");
        user.setPassword("Test12345!");

        when(userRepository.existsByUsername("LucaLoi"))
                .thenReturn(true);

        // ACT + ASSERT
        DuplicateUserException exception = assertThrows(
                DuplicateUserException.class,
                () -> userService.createUser(user)
        );

        assertEquals(
                "Username già utilizzato",
                exception.getMessage()
        );

        verify(userRepository).existsByUsername("LucaLoi");

        verify(userRepository, never())
                .existsByEmail(anyString());

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void createUser_shouldThrowException_whenEmailAlreadyExists() {

        // ARRANGE
        User user = new User();

        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca.test@example.com");
        user.setPassword("Test12345!");

        when(userRepository.existsByUsername("LucaLoi"))
                .thenReturn(false);

        when(userRepository.existsByEmail("luca.test@example.com"))
                .thenReturn(true);

        // ACT + ASSERT
        DuplicateUserException exception = assertThrows(
                DuplicateUserException.class,
                () -> userService.createUser(user)
        );

        assertEquals(
                "Email già utilizzata",
                exception.getMessage()
        );

        verify(userRepository).existsByUsername("LucaLoi");

        verify(userRepository).existsByEmail("luca.test@example.com");

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void deleteUser_shouldReturnTrue_whenUserExists() {

        // ARRANGE
        Long userId = 1L;

        when(userRepository.existsById(userId))
                .thenReturn(true);

        // ACT
        boolean result = userService.deleteUser(userId);

        // ASSERT
        assertTrue(result);

        verify(userRepository).existsById(userId);

        verify(userRepository).deleteById(userId);
    }

    @Test
    void deleteUser_shouldReturnFalse_whenUserDoesNotExist() {

        // ARRANGE
        Long userId = 99L;

        when(userRepository.existsById(userId))
                .thenReturn(false);

        // ACT
        boolean result = userService.deleteUser(userId);

        // ASSERT
        assertFalse(result);

        verify(userRepository).existsById(userId);

        verify(userRepository, never())
                .deleteById(anyLong());
    }

    @Test
    void updateUser_shouldUpdateAllEditableFields() {

        // ARRANGE
        Long userId = 1L;

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setUsername("vecchio_username");
        existingUser.setName("Vecchio");
        existingUser.setSurname("Cognome");
        existingUser.setEmail("vecchio@example.com");
        existingUser.setBio("Vecchia biografia");
        existingUser.setActive(true);

        User updatedData = new User();
        updatedData.setUsername("nuovo_username");
        updatedData.setName("Luca");
        updatedData.setSurname("Loi");
        updatedData.setEmail("nuovo@example.com");
        updatedData.setBio("Nuova biografia");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        User result = userService.updateUser(userId, updatedData);

        // ASSERT
        assertNotNull(result);
        assertEquals("nuovo_username", result.getUsername());
        assertEquals("Luca", result.getName());
        assertEquals("Loi", result.getSurname());
        assertEquals("nuovo@example.com", result.getEmail());
        assertEquals("Nuova biografia", result.getBio());

        // Lo stato active deve rimanere invariato
        assertTrue(result.isActive());

        verify(userRepository).save(existingUser);
    }

    @Test
    void updateUser_shouldReturnNull_whenUserDoesNotExist() {

        // ARRANGE
        Long userId = 99L;

        User updatedData = new User();
        updatedData.setUsername("nuovo_username");
        updatedData.setName("Luca");
        updatedData.setSurname("Loi");
        updatedData.setEmail("nuovo@example.com");

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        // ACT
        User result = userService.updateUser(userId, updatedData);

        // ASSERT
        assertNull(result);

        verify(userRepository).findById(userId);

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void updateUser_shouldThrowException_whenUsernameAlreadyExists() {

        // ARRANGE
        Long userId = 1L;

        // Utente già presente nel database
        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setUsername("LucaLoi");
        existingUser.setName("Luca");
        existingUser.setEmail("luca@example.com");

        // Nuovi dati richiesti
        User updatedData = new User();
        updatedData.setUsername("MarioRossi");
        updatedData.setName("Luca");
        updatedData.setEmail("luca@example.com");

        // Simuliamo il recupero dell'utente
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(existingUser));

        // Simuliamo uno username già utilizzato
        when(userRepository.existsByUsername("MarioRossi"))
                .thenReturn(true);

        // ACT + ASSERT
        DuplicateUserException exception = assertThrows(
                DuplicateUserException.class,
                () -> userService.updateUser(userId, updatedData)
        );

        assertEquals(
                "Username già utilizzato",
                exception.getMessage()
        );

        // Verifichiamo che il controllo sia stato eseguito
        verify(userRepository).existsByUsername("MarioRossi");

        // Nessuna modifica deve essere salvata
        verify(userRepository, never())
                .save(any(User.class));

        // L'utente originale deve rimanere invariato
        assertEquals("LucaLoi", existingUser.getUsername());
    }

    @Test
    void updateUser_shouldThrowException_whenEmailAlreadyExists() {

        // ARRANGE
        Long userId = 1L;

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setUsername("LucaLoi");
        existingUser.setName("Luca");
        existingUser.setEmail("luca@example.com");

        User updatedData = new User();
        updatedData.setUsername("LucaLoi");
        updatedData.setName("Luca");
        updatedData.setEmail("mario@example.com");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.existsByEmail("mario@example.com"))
                .thenReturn(true);

        // ACT + ASSERT
        DuplicateUserException exception = assertThrows(
                DuplicateUserException.class,
                () -> userService.updateUser(userId, updatedData)
        );

        assertEquals(
                "Email già utilizzata",
                exception.getMessage()
        );

        verify(userRepository).existsByEmail("mario@example.com");

        verify(userRepository, never())
                .save(any(User.class));

        // L'email originale non deve cambiare
        assertEquals("luca@example.com", existingUser.getEmail());
    }

    @Test
    void updateUser_shouldAllowUnchangedUsernameAndEmail() {

        // ARRANGE
        Long userId = 1L;

        User existingUser = new User();
        existingUser.setId(userId);
        existingUser.setUsername("LucaLoi");
        existingUser.setEmail("luca@example.com");
        existingUser.setName("Luca");
        existingUser.setBio("Vecchia biografia");

        User updatedData = new User();
        updatedData.setUsername("LucaLoi");
        updatedData.setEmail("luca@example.com");
        updatedData.setName("Luca");
        updatedData.setBio("Nuova biografia");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        User result = userService.updateUser(userId, updatedData);

        // ASSERT
        assertNotNull(result);
        assertEquals("LucaLoi", result.getUsername());
        assertEquals("luca@example.com", result.getEmail());
        assertEquals("Nuova biografia", result.getBio());

        // Non devono essere eseguiti controlli sui duplicati
        verify(userRepository, never())
                .existsByUsername(anyString());

        verify(userRepository, never())
                .existsByEmail(anyString());

        verify(userRepository).save(existingUser);
    }

}