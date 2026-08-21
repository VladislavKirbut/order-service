package com.innowise.orderservice.exception;

public class ItemNotFoundException extends RuntimeException {

    public ItemNotFoundException(Long id) {
        super("Item with id: " + id + " not found");
    }

    public ItemNotFoundException(String message) {
        super(message);
    }

}
