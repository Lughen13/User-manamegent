package com.example.user_management.repository;

import com.example.user_management.entities.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void searchUsers_shouldFindUsersByPartialName() {

        // ARRANGE
        User user = new User();

        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca.repository@example.com");
        user.setPassword("hash-di-test");
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        userRepository.saveAndFlush(user);

        // ACT
        List<User> result =
                userRepository.searchUsers(null, "Lu", null);

        // ASSERT
        assertEquals(1, result.size());
        assertEquals("Luca", result.get(0).getName());
        assertEquals("LucaLoi", result.get(0).getUsername());
    }

    @Test
    void searchUsers_shouldIgnoreCase_whenSearchingByName() {

        // ARRANGE
        User user = new User();

        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca.case@example.com");
        user.setPassword("hash-di-test");
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        userRepository.saveAndFlush(user);

        // ACT
        List<User> result =
                userRepository.searchUsers(null, "lUc", null);

        // ASSERT
        assertEquals(1, result.size());
        assertEquals("Luca", result.get(0).getName());
    }

    @Test
    void searchUsers_shouldFindUserByEmail() {

        // ARRANGE
        User user = new User();

        user.setUsername("LucaLoi");
        user.setName("Luca");
        user.setSurname("Loi");
        user.setEmail("luca.email@example.com");
        user.setPassword("hash-di-test");
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        userRepository.saveAndFlush(user);

        // ACT
        List<User> result = userRepository.searchUsers(
                "luca.email@example.com",
                null,
                null
        );

        // ASSERT
        assertEquals(1, result.size());

        assertEquals(
                "LucaLoi",
                result.get(0).getUsername()
        );

        assertEquals(
                "luca.email@example.com",
                result.get(0).getEmail()
        );
    }

    @Test
    void searchUsers_shouldReturnOnlyActiveUsers() {

        // ARRANGE
        User activeUser = new User();
        activeUser.setUsername("LucaLoi");
        activeUser.setName("Luca");
        activeUser.setSurname("Loi");
        activeUser.setEmail("luca.active@example.com");
        activeUser.setPassword("hash-di-test");
        activeUser.setActive(true);
        activeUser.setCreatedAt(LocalDateTime.now());

        User inactiveUser = new User();
        inactiveUser.setUsername("MarioRossi");
        inactiveUser.setName("Mario");
        inactiveUser.setSurname("Rossi");
        inactiveUser.setEmail("mario.inactive@example.com");
        inactiveUser.setPassword("hash-di-test");
        inactiveUser.setActive(false);
        inactiveUser.setCreatedAt(LocalDateTime.now());

        userRepository.saveAndFlush(activeUser);
        userRepository.saveAndFlush(inactiveUser);

        // ACT
        List<User> result =
                userRepository.searchUsers(null, null, true);

        // ASSERT
        assertEquals(1, result.size());

        assertEquals(
                "LucaLoi",
                result.get(0).getUsername()
        );

        assertTrue(result.get(0).isActive());
    }

    @Test
    void searchUsers_shouldApplyCombinedFilters() {

        // ARRANGE
        User activeLuca = new User();
        activeLuca.setUsername("LucaAttivo");
        activeLuca.setName("Luca");
        activeLuca.setSurname("Rossi");
        activeLuca.setEmail("luca.attivo@example.com");
        activeLuca.setPassword("hash-di-test");
        activeLuca.setActive(true);
        activeLuca.setCreatedAt(LocalDateTime.now());

        User inactiveLuca = new User();
        inactiveLuca.setUsername("LucaInattivo");
        inactiveLuca.setName("Luca");
        inactiveLuca.setSurname("Bianchi");
        inactiveLuca.setEmail("luca.inattivo@example.com");
        inactiveLuca.setPassword("hash-di-test");
        inactiveLuca.setActive(false);
        inactiveLuca.setCreatedAt(LocalDateTime.now());

        User activeMario = new User();
        activeMario.setUsername("MarioAttivo");
        activeMario.setName("Mario");
        activeMario.setSurname("Verdi");
        activeMario.setEmail("mario.attivo@example.com");
        activeMario.setPassword("hash-di-test");
        activeMario.setActive(true);
        activeMario.setCreatedAt(LocalDateTime.now());

        userRepository.saveAndFlush(activeLuca);
        userRepository.saveAndFlush(inactiveLuca);
        userRepository.saveAndFlush(activeMario);

        // ACT
        List<User> result =
                userRepository.searchUsers(null, "Lu", true);

        // ASSERT
        assertEquals(1, result.size());
        assertEquals("LucaAttivo", result.get(0).getUsername());
        assertTrue(result.get(0).isActive());
    }

    @Test
    void saveUser_shouldFail_whenUsernameAlreadyExists() {

        // ARRANGE
        User user1 = new User();
        user1.setUsername("LucaLoi");
        user1.setName("Luca");
        user1.setSurname("Loi");
        user1.setEmail("luca1@example.com");
        user1.setPassword("hash-di-test");
        user1.setCreatedAt(LocalDateTime.now());

        User user2 = new User();
        user2.setUsername("LucaLoi");
        user2.setName("Mario");
        user2.setSurname("Rossi");
        user2.setEmail("mario2@example.com");
        user2.setPassword("hash-di-test");
        user2.setCreatedAt(LocalDateTime.now());

        // ACT
        userRepository.saveAndFlush(user1);

        // ASSERT
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user2)
        );
    }

    @Test
    void saveUser_shouldFail_whenEmailAlreadyExists() {

        // ARRANGE
        User user1 = new User();
        user1.setUsername("LucaLoi");
        user1.setName("Luca");
        user1.setSurname("Loi");
        user1.setEmail("duplicata@example.com");
        user1.setPassword("hash-di-test");
        user1.setCreatedAt(LocalDateTime.now());

        User user2 = new User();
        user2.setUsername("MarioRossi");
        user2.setName("Mario");
        user2.setSurname("Rossi");
        user2.setEmail("duplicata@example.com");
        user2.setPassword("hash-di-test");
        user2.setCreatedAt(LocalDateTime.now());

        // ACT
        userRepository.saveAndFlush(user1);

        // ASSERT
        assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(user2)
        );
    }
}