package com.innowise.orderservice.jwt;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JwtClaims {

    public static final String EMAIL = "email";
    public static final String ROLES = "roles";

}
