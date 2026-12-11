package com.example.user_management.exception;

public class InvalidPaginationException
        extends IllegalArgumentException {

    public InvalidPaginationException(String message) {
        super(message);
    }
}