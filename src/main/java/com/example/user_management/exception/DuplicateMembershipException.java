package com.example.user_management.exception;

public class DuplicateMembershipException extends RuntimeException {

    public DuplicateMembershipException(String message) {
        super(message);
    }
}