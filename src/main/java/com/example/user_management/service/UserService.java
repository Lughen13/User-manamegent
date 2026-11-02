package com.example.user_management.service;

import com.example.user_management.model.User;
import com.example.user_management.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        Optional<User> result = userRepository.findById(id);

        if (result.isPresent()) {
            return result.get();
        }

        return null;
    }

    public User createUser(User user) {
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