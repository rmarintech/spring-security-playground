package com.rubenmarin.springsecurityplayground;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.*;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

class JwtTest {

    @Test
    void shouldRejectJwtSignedWithDifferentKey() throws Exception {
        //Firma inválida.

        // 1. Generate RSA keys
        KeyPair keyPair1 = generateKeyPair();
        KeyPair keyPair2 = generateKeyPair();

        // 2. Configure encoder
        JwtEncoder encoder = createEncoder(keyPair1);

        // 3. Define JWT claims
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("spring-security-playground")
                .subject("admin")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .claim("roles", List.of("ADMIN"))
                .build();

        // 4. Generate signed JWT
        String token = encoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();

        // 5. Configure decoder
        JwtDecoder decoder = createDecoder(keyPair2);

        // 6. Validate and decode JWT
        BadJwtException exception = Assertions.assertThrows(BadJwtException.class, () -> {
            decoder.decode(token);
        });


        Assertions.assertEquals(
                "An error occurred while attempting to decode the Jwt: " +
                        "Signed JWT rejected: Invalid signature",
                exception.getMessage());

    }

    @Test
    void shouldRejectExpiredJwt() throws Exception {
        //Token expirado

        // 1. Generate RSA keys
        KeyPair keyPair = generateKeyPair();

        // 2. Configure encoder
        JwtEncoder encoder = createEncoder(keyPair);

        // 3. Define JWT claims
        Instant issuedAt = Instant.now().minusSeconds(3600);
        Instant expiresAt = issuedAt.plusSeconds(100);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("spring-security-playground")
                .subject("admin")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("roles", List.of("ADMIN"))
                .build();

        // 4. Generate signed JWT
        String token = encoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();

        // 5. Configure decoder
        JwtDecoder decoder = createDecoder(keyPair);

        // 6. Validate and decode JWT
        JwtValidationException exception = Assertions.assertThrows(JwtValidationException.class, () -> {
            decoder.decode(token);
        });

        Assertions.assertTrue(exception.getMessage().contains("Jwt expired "));
    }

    @Test
    void shouldRejectModifiedJwt() throws Exception {
        // Token manipulado

        // 1. Generate RSA keys
        KeyPair keyPair = generateKeyPair();

        // 2. Configure encoder
        JwtEncoder encoder = createEncoder(keyPair);

        // 3. Define JWT claims
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("spring-security-playground")
                .subject("admin")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .claim("roles", List.of("ADMIN"))
                .build();

        // 4. Generate signed JWT
        String token = encoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();

        // ******************* MODIFY PAYLOAD BEGIN

        String[] parts = token.split("\\.");

        // Decode payload
        String payload = new String(
                Base64.getUrlDecoder().decode(parts[1]),
                StandardCharsets.UTF_8
        );

        // Modify payload
        String modifiedPayload = payload.replace("admin", "another-user");
        Assertions.assertNotEquals(payload, modifiedPayload);

        // Encode modified payload
        String encodedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        modifiedPayload.getBytes(StandardCharsets.UTF_8)
                );

        // Rebuild token preserving original signature
        String newToken = parts[0] + "." + encodedPayload + "." + parts[2];
        // ******************* MODIFY PAYLOAD END

        // 5. Configure decoder
        JwtDecoder decoder = createDecoder(keyPair);

        // 6. Validate and decode JWT
        BadJwtException exception = Assertions.assertThrows(BadJwtException.class, () -> {
            decoder.decode(newToken);
        });

        Assertions.assertTrue(exception.getMessage().contains("Invalid signature"));
    }

    @Test
    void shouldGenerateAndValidateJwt() throws Exception {

        // 1. Generate RSA keys
        KeyPair keyPair = generateKeyPair();

        // 2. Configure encoder
        JwtEncoder encoder = createEncoder(keyPair);

        // 3. Define JWT claims
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("spring-security-playground")
                .subject("admin")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .claim("roles", List.of("ADMIN"))
                .build();

        // 4. Generate signed JWT
        String token = encoder
                .encode(JwtEncoderParameters.from(claims))
                .getTokenValue();

        // 5. Configure decoder
        JwtDecoder decoder = createDecoder(keyPair);

        // 6. Validate and decode JWT
        Jwt jwt = decoder.decode(token);

        // 7. Check claims
        Assertions.assertEquals("admin", jwt.getSubject());
        Assertions.assertEquals(List.of("ADMIN"), jwt.getClaimAsStringList("roles"));
    }

    private KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private JwtDecoder createDecoder(KeyPair keyPair) {
        return NimbusJwtDecoder
                .withPublicKey((RSAPublicKey) keyPair.getPublic())
                .build();
    }

    private JwtEncoder createEncoder(KeyPair keyPair) {
        return NimbusJwtEncoder
                .withKeyPair(
                        (RSAPublicKey) keyPair.getPublic(),
                        (RSAPrivateKey) keyPair.getPrivate()
                )
                .build();
    }
}