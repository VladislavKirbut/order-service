package com.innowise.orderservice.jwt;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

public interface JwtService {

    Long extractUserId(String token);

    String extractEmail(String token);

    void validateToken(String token);

    List<GrantedAuthority> extractAuthorities(String token);

}
