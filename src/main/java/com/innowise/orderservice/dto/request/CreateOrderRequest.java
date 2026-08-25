package com.innowise.orderservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(

        @Valid
        @NotNull(message = "Items cannot be null")
        List<CreateOrderItemRequest> items

) {
}
