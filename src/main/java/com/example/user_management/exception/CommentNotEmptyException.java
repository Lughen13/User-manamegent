package com.example.user_management.exception;

public class CommentNotEmptyException extends RuntimeException {

    public CommentNotEmptyException(String message) {
        super(message);
    }
}