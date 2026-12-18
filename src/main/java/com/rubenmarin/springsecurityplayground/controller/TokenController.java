package com.rubenmarin.springsecurityplayground.controller;

import com.rubenmarin.springsecurityplayground.config.JwtConfig;
import com.rubenmarin.springsecurityplayground.service.JwtService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TokenController {

    private final JwtService jwtService;

    public TokenController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    public ResponseEntity<TokenDTO> getToken(Authentication authentication) {


        String accessToken = jwtService.generateToken(authentication);

        String tokenType = "Bearer";
        long expiresIn = JwtConfig.TOKEN_DURATION_SECONDS;
        TokenDTO token = new TokenDTO(accessToken, tokenType, expiresIn);


        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(token);
    }
}
