
package com.paytabs.transaction_router.service;

import com.paytabs.transaction_router.dto.TransactionRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class TransactionRouterService {

    private final RestClient restClient;

    public TransactionRouterService(
            @Value("${banking.engine.url}") String engineUrl,
            @Value("${banking.engine.username}") String username,
            @Value("${banking.engine.password}") String password) {

        this.restClient = RestClient.builder()
                .baseUrl(engineUrl)
                .defaultHeaders(headers ->
                        headers.setBasicAuth(username, password))
                .build();
    }

    public Map<String, Object> route(TransactionRequest request) {

        if (request == null ||
                request.card_number() == null ||
                request.pin() == null ||
                request.amount() == null ||
                request.type() == null ||
                request.card_number().isBlank() ||
                request.pin().isBlank()) {

            return Map.of(
                    "status", "FAILED",
                    "message", "Missing required fields"
            );
        }

        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            return Map.of(
                    "status", "FAILED",
                    "message", "Invalid amount"
            );
        }

        if (!request.type().equals("withdraw") &&
                !request.type().equals("topup")) {

            return Map.of(
                    "status", "FAILED",
                    "message", "Invalid transaction type"
            );
        }

        if (!request.card_number().startsWith("4")) {

            // Record the decline in Banking Engine.
            // Never send the PIN to the audit endpoint.
            try {
                restClient.post()
                        .uri("/internal/transaction-declines")
                        .body(Map.of(
                                "card_number", request.card_number(),
                                "amount", request.amount(),
                                "type", request.type()
                        ))
                        .retrieve()
                        .toBodilessEntity();

            } catch (Exception ex) {
                // Audit failure must be visible to operators.
                // Never log the PIN or full card number.
                System.err.println(
                        "Failed to record unsupported card-range decline: "
                        + ex.getClass().getSimpleName()
                );
            }

            return Map.of(
                    "status", "FAILED",
                    "message", "Card range not supported"
            );
        }

        return restClient.post()
                .uri("/process")
                .body(request)
                .retrieve()
                .body(
                        new ParameterizedTypeReference<
                                Map<String, Object>>() {}
                );
    }
}
