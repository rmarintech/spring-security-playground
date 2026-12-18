package com.rubenmarin.springsecurityplayground.controller;

public record TokenDTO(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
