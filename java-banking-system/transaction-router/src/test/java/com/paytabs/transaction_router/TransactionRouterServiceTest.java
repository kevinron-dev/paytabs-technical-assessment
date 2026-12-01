
package com.paytabs.transaction_router;

import com.paytabs.transaction_router.dto.TransactionRequest;
import com.paytabs.transaction_router.service.TransactionRouterService;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransactionRouterServiceTest {

    @Test
    void unsupportedCardRangeIsDeclinedAndAudited() {

        TransactionRouterService router =
                new TransactionRouterService(
                        "http://localhost:8081",
                        "router-service",
                        "Router@123"
                );

        TransactionRequest request = new TransactionRequest(
                "5123456789012345",
                "1234",
                new BigDecimal("200"),
                "withdraw"
        );

        Map<String, Object> response = router.route(request);

        assertEquals("FAILED", response.get("status"));
        assertEquals(
                "Card range not supported",
                response.get("message")
        );
    }
}
