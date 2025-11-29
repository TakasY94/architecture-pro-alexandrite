package com.example.firstService;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.context.Context;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class CalculationClient {

    private final WebClient webClient;

    public CalculationClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://localhost:8088")
                .build();
    }

    public String calculatePrice(String orderId) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/calculate")
                        .queryParam("orderId", orderId)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}