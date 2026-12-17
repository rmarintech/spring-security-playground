package com.rubenmarin.springsecurityplayground.controller;

import java.util.List;

public record ProfileDTO(
        String username,
        List<String> authorities,
        boolean authenticated,
        String adminInfo
) {
}
