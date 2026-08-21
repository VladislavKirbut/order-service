package com.innowise.orderservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;

import java.util.List;

@Builder
public record UpdateOrderRequest(

        @NotEmpty(message = "Items must not be empty")
        @Valid
        List<CreateOrderItemRequest> items

) {
}
