package com.campuslend.backend.security;

import com.campuslend.backend.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class TokenService {
    @Value("${app.jwt.expiration}")
    private Duration expirationTime;

    private final JwtEncoder jwtEncoder;

    public String generateToken(User user){
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("campuslend")
                .issuedAt(now)
                .expiresAt(now.plus(expirationTime))
                .subject(user.getId().toString())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
    }

}
