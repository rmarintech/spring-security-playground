package com.rubenmarin.orderservice.controller;

import com.rubenmarin.orderservice.client.InternalApiClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final InternalApiClient internalApiClient;

    public OrderController(InternalApiClient internalApiClient) {
        this.internalApiClient = internalApiClient;
    }

    @GetMapping("/api/orders/internal")
    public String getInternalInformation() {
        return internalApiClient.getInternalInformation();
    }
}