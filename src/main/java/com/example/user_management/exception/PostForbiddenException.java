package com.example.user_management.exception;

public class PostForbiddenException extends RuntimeException {

    public PostForbiddenException(String message) {
        super(message);
    }
}