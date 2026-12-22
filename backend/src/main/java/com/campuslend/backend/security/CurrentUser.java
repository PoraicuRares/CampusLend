package com.campuslend.backend.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Objects;
import java.util.UUID;

public class CurrentUser {
    public static UUID id(Jwt jwt){
        return UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
    }
}
