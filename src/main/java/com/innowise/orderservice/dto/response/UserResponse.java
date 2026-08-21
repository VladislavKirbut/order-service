package com.innowise.orderservice.dto.response;

import lombok.Builder;

@Builder
public record UserResponse(

        Long id,
        String name,
        String surname,
        String email,
        Boolean active

) {
}
