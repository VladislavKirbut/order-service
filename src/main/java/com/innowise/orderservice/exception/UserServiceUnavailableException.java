package com.innowise.orderservice.exception;

public class UserServiceUnavailableException extends RuntimeException {

    public UserServiceUnavailableException() {
        super("User Service is currently unavailable");
    }

    public UserServiceUnavailableException(String message) {
        super(message);
    }

}
