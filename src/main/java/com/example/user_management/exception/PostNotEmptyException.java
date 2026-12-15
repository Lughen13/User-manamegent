package com.example.user_management.exception;

public class PostNotEmptyException extends RuntimeException {

    public PostNotEmptyException(String message) {
        super(message);
    }
}