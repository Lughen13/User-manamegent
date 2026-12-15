package com.example.user_management.exception;

public class UserNotMemberException extends RuntimeException {

    public UserNotMemberException(String message) {
        super(message);
    }
}