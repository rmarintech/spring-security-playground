package com.rubenmarin.orderservice.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import static org.springframework.security.oauth2.client.web.client.RequestAttributeClientRegistrationIdResolver.clientRegistrationId;
import static org.springframework.security.oauth2.client.web.client.RequestAttributePrincipalResolver.principal;

@Component
public class InternalApiClient {

    private final RestClient restClient;

    public InternalApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public String getInternalInformation() {

        return restClient.get()
                .uri("/api/internal")
                .attributes(clientRegistrationId("order-service"))
                .attributes(principal("order-service"))
                .retrieve()
                .body(String.class);
    }
}