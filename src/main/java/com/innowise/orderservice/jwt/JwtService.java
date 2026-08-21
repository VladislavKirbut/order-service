package com.innowise.orderservice.jwt;

public interface JwtService {

    Long extractUserId(String token);

    String extractEmail(String token);

    void validateToken(String token);

}
