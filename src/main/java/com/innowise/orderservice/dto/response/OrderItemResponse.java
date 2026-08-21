package com.innowise.orderservice.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record OrderItemResponse(

        Long id,
        Long itemId,
        String itemName,
        BigDecimal itemPrice,
        Integer quantity

) {
}
