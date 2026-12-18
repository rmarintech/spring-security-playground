package com.rubenmarin.orderservice.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.oauth2.client.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import static org.springframework.security.oauth2.client.web.client.RequestAttributeClientRegistrationIdResolver.clientRegistrationId;
import static org.springframework.security.oauth2.client.web.client.RequestAttributePrincipalResolver.principal;


@Component
public class TokenRunner implements ApplicationRunner {

    private final OAuth2AuthorizedClientManager authorizedClientManager;
    private final RestClient restClient;

    public TokenRunner(OAuth2AuthorizedClientManager authorizedClientManager, RestClient restClient) {
        this.authorizedClientManager = authorizedClientManager;
        this.restClient = restClient;
    }

    @Override
    public void run(ApplicationArguments args) {

        String response = restClient.get()
                .uri("/api/internal")
                .attributes(clientRegistrationId("order-service"))
                .attributes(principal("order-service"))
                .retrieve()
                .body(String.class);

        System.out.println("Response: " + response);
    }

    public void run2(ApplicationArguments args) throws InterruptedException {


        // Get Access Token
        OAuth2AuthorizeRequest request =
                OAuth2AuthorizeRequest
                        .withClientRegistrationId("order-service")
                        .principal("order-service")
                        .build();

        OAuth2AuthorizedClient authorizedClient = authorizedClientManager.authorize(request);

        if (authorizedClient == null) {
            throw new IllegalStateException("Authorization failed");
        }

        System.out.println("Access Token obtained successfully");
        System.out.println("Expires at: " + authorizedClient.getAccessToken().getExpiresAt());

        // comunicación entre microservicios
        RestClient restClient = RestClient.create();

        String response = restClient.get()
                .uri("http://localhost:8080/api/internal")
                .headers(headers -> headers.setBearerAuth(
                        authorizedClient.getAccessToken().getTokenValue()
                ))
                .retrieve()
                .body(String.class);

        System.out.println("Response: " + response);

        // reutilización del token
        OAuth2AuthorizedClient secondClient = authorizedClientManager.authorize(request);

        boolean sameToken = authorizedClient.getAccessToken()
                .getTokenValue()
                .equals(secondClient.getAccessToken().getTokenValue());

        System.out.println("Same token: " + sameToken);

// comprobar la renovación automática
        System.out.println("Waiting 35 seconds...");
        Thread.sleep(35000);
        OAuth2AuthorizedClient thirdClient = authorizedClientManager.authorize(request);

        boolean renewedToken = !authorizedClient.getAccessToken()
                .getTokenValue()
                .equals(thirdClient.getAccessToken().getTokenValue());

        System.out.println("Token renewed: " + renewedToken);
        System.out.println("New expiration: " + thirdClient.getAccessToken().getExpiresAt());
    }
}