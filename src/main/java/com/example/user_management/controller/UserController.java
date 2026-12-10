package com.example.user_management.controller;

import com.example.user_management.api.UserApi;
import com.example.user_management.entities.Community;
import com.example.user_management.entities.Post;
import com.example.user_management.entities.User;
import com.example.user_management.model.CreateUserRequest;
import com.example.user_management.model.UpdateUserRequest;
import com.example.user_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UserController implements UserApi {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Override
    public ResponseEntity<com.example.user_management.model.User> usersUserIdGet(
            Integer userId) {

        User user = userService.getUserById(userId.longValue());

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        com.example.user_management.model.User response =
                new com.example.user_management.model.User();

        response.setUserId(user.getId().intValue());
        response.setUsername(user.getUsername());
        response.setName(user.getName());
        response.setSurname(user.getSurname());
        response.setEmail(user.getEmail());

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<com.example.user_management.model.User> usersUserIdPut(
            Integer userId,
            UpdateUserRequest updateUserRequest) {

        User userData = new User();

        userData.setUsername(updateUserRequest.getUsername());
        userData.setName(updateUserRequest.getName());
        userData.setSurname(updateUserRequest.getSurname());
        userData.setEmail(updateUserRequest.getEmail());
        userData.setBio(updateUserRequest.getBio());

        User updatedUser =
                userService.updateUser(userId.longValue(), userData);

        if (updatedUser == null) {
            return ResponseEntity.notFound().build();
        }

        com.example.user_management.model.User response =
                new com.example.user_management.model.User();

        response.setUserId(updatedUser.getId().intValue());
        response.setUsername(updatedUser.getUsername());
        response.setName(updatedUser.getName());
        response.setSurname(updatedUser.getSurname());
        response.setEmail(updatedUser.getEmail());

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> usersUserIdDelete(Integer userId) {

        boolean deleted = userService.deleteUser(userId.longValue());

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<com.example.user_management.model.User> usersPost(
            @Valid CreateUserRequest createUserRequest) {

        User user = new User();

        user.setUsername(createUserRequest.getUsername());
        user.setName(createUserRequest.getName());
        user.setSurname(createUserRequest.getSurname());
        user.setEmail(createUserRequest.getEmail());
        user.setPassword(createUserRequest.getPassword());

        User savedUser = userService.createUser(user);

        com.example.user_management.model.User response =
                new com.example.user_management.model.User();

        response.setUserId(savedUser.getId().intValue());
        response.setUsername(savedUser.getUsername());
        response.setName(savedUser.getName());
        response.setSurname(savedUser.getSurname());
        response.setEmail(savedUser.getEmail());

        return ResponseEntity.status(201).body(response);
    }


    private com.example.user_management.model.User convertToModel(
            com.example.user_management.entities.User entity) {

        com.example.user_management.model.User model =
                new com.example.user_management.model.User();


        return model;
    }



    @GetMapping("/users/search")
    public List<com.example.user_management.entities.User> searchUsers(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active) {

        return userService.searchUsers(email, name, active);
    }

    @GetMapping("/users/{userId}/posts")
    public List<Post> getPostsByUserId(
            @PathVariable Long userId) {

        return userService.getPostsByUserId(userId);
    }

    @GetMapping("/users/{userId}/communities")
    public List<Community> getCommunitiesByUserId(
            @PathVariable Long userId) {

        return userService.getCommunitiesByUserId(userId);
    }
}