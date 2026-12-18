package com.rubenmarin.springsecurityplayground.service;

import com.rubenmarin.springsecurityplayground.config.JwtConfig;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String generateToken(Authentication authentication) {

        // 1. Define JWT claims
        Instant now = Instant.now();

        String subject = authentication.getName();
        List<String> roleList = authentication.getAuthorities()
                .stream()
                .filter(auth -> auth.getAuthority().startsWith("ROLE_"))
                .map(auth -> auth.getAuthority().substring(5))
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtConfig.ISSUER)
                .audience(List.of(JwtConfig.AUDIENCE))
                .subject(subject)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(JwtConfig.TOKEN_DURATION_SECONDS))
                .claim("roles", roleList)
                .build();

        //  Generate signed JWT
        String token = jwtEncoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();

        return token;
    }
}
