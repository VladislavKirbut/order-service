package com.innowise.orderservice.jwt.impl;

import com.innowise.orderservice.exception.InvalidTokenException;
import com.innowise.orderservice.exception.TokenExpiredException;
import com.innowise.orderservice.jwt.JwtClaims;
import com.innowise.orderservice.jwt.JwtProperties;
import com.innowise.orderservice.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;

    @Override
    public Long extractUserId(String token) {

        return Long.valueOf(extractClaims(token).getSubject());
    }

    @Override
    public String extractEmail(String token) {

        String email = extractClaims(token)
                .get(JwtClaims.EMAIL, String.class);

        if (email == null) {
            throw new InvalidTokenException("Email claim is missing");
        }

        return email;
    }

    @Override
    public void validateToken(String token) {
        try {
            extractClaims(token);

        } catch (ExpiredJwtException ex) {
            throw new TokenExpiredException("Token has expired");
        } catch (JwtException ex) {
            throw new InvalidTokenException("Invalid token");
        }
    }


    private Claims extractClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(jwtProperties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
