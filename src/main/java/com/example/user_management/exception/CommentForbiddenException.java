package com.example.user_management.exception;

public class CommentForbiddenException extends RuntimeException {

    public CommentForbiddenException(String message) {
        super(message);
    }
}