
package com.paytabs.banking_engine.controller;

import com.paytabs.banking_engine.service.TransactionLogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/internal")
public class InternalAuditController {

    private final TransactionLogService logService;

    public InternalAuditController(
            TransactionLogService logService) {
        this.logService = logService;
    }

    public record DeclineAuditRequest(
            String card_number,
            BigDecimal amount,
            String type
    ) {}

    @PostMapping("/transaction-declines")
    public ResponseEntity<Map<String, String>> recordDecline(
            @RequestBody DeclineAuditRequest request) {

        try {
            logService.saveRouterDecline(
                    request.card_number(),
                    request.amount(),
                    request.type()
            );

            return ResponseEntity.ok(
                    Map.of("status", "RECORDED")
            );

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "status", "FAILED",
                            "message", "Invalid audit event"
                    ));
        }
    }
}
