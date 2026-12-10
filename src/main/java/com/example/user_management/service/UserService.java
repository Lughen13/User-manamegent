package com.example.user_management.service;

import com.example.user_management.entities.User;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.entities.Post;
import com.example.user_management.repository.PostRepository;
import org.springframework.stereotype.Service;
import com.example.user_management.entities.Community;
import com.example.user_management.repository.CommunityRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.user_management.exception.DuplicateUserException;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommunityRepository communityRepository;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserService(
            UserRepository userRepository,
            PostRepository postRepository,
            CommunityRepository communityRepository) {

        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.communityRepository = communityRepository;
    }
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public List<Post> getPostsByUserId(Long userId) {
        return postRepository.findByUserId(userId);
    }

    public List<Community> getCommunitiesByUserId(Long userId) {
        return communityRepository.findCommunitiesByUserId(userId);
    }

    public User getUserById(Long id) {
        Optional<User> result = userRepository.findById(id);

        if (result.isPresent()) {
            return result.get();
        }

        return null;
    }
    public void deleteUserById(Long id) {

    }

    public User createUser(User user) {

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateUserException(
                    "Username già utilizzato"
            );
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateUserException(
                    "Email già utilizzata"
            );
        }

        user.setCreatedAt(LocalDateTime.now());

        String encodedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(encodedPassword);

        return userRepository.save(user);
    }

    public User updateUser(Long id, User userData) {

        User user = getUserById(id);

        if (user == null) {
            return null;
        }

        // Controllo username duplicato
        if (!user.getUsername().equals(userData.getUsername())) {

            if (userRepository.existsByUsername(userData.getUsername())) {
                throw new DuplicateUserException(
                        "Username già utilizzato"
                );
            }
        }

        // Controllo email duplicata
        if (!user.getEmail().equals(userData.getEmail())) {

            if (userRepository.existsByEmail(userData.getEmail())) {
                throw new DuplicateUserException(
                        "Email già utilizzata"
                );
            }
        }

        // Aggiornamento dei dati
        user.setUsername(userData.getUsername());
        user.setName(userData.getName());
        user.setSurname(userData.getSurname());
        user.setEmail(userData.getEmail());
        user.setBio(userData.getBio());

        return userRepository.save(user);
    }

    public boolean deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            return false;
        }


        userRepository.deleteById(id);
        return true;
    }


    public List<User> searchUsers(String email, String name, Boolean active) {
        return userRepository.searchUsers(email, name, active);
    }
}