package com.example.user_management.service;

import com.example.user_management.model.User;
import com.example.user_management.repository.UserRepository;
import com.example.user_management.model.Post;
import com.example.user_management.repository.PostRepository;
import org.springframework.stereotype.Service;
import com.example.user_management.model.Community;
import com.example.user_management.repository.CommunityRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommunityRepository communityRepository;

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

    public User createUser(User user) {
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public User updateUser(Long id, User userData) {
        User user = getUserById(id);

        if (user == null) {
            return null;
        }

        user.setName(userData.getName());
        user.setEmail(userData.getEmail());
        user.setActive(userData.isActive());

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