package com.example.user_management.exception;

public class CommunityNotEmptyException extends RuntimeException {

    public CommunityNotEmptyException(String message) {
        super(message);
    }
}