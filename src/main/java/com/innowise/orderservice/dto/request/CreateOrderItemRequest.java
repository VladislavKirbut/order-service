package com.innowise.orderservice.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOrderItemRequest(

        @NotNull(message = "Item id must not be null")
        Long itemId,

        @NotNull(message = "Quantity must not be null")
        @Positive(message = "Quantity must be a positive number")
        Integer quantity

) {
}
