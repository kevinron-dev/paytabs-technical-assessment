
package com.paytabs.transaction_router.controller;

import com.paytabs.transaction_router.dto.TransactionRequest;
import com.paytabs.transaction_router.service.CustomerCardService;
import com.paytabs.transaction_router.service.TransactionRouterService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
public class TransactionController {

    private final TransactionRouterService routerService;
    private final CustomerCardService customerCardService;

    public TransactionController(
            TransactionRouterService routerService,
            CustomerCardService customerCardService) {

        this.routerService = routerService;
        this.customerCardService = customerCardService;
    }

    @PostMapping("/transaction")
    public ResponseEntity<?> transaction(
            @RequestBody TransactionRequest request,
            Authentication authentication) {

        customerCardService.validateOwnership(
            authentication.getName(),
            request.card_number()
        );

        return ResponseEntity.ok(
            routerService.route(request)
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(
            AccessDeniedException ex) {

        return ResponseEntity.status(403).body(
            java.util.Map.of(
                "status", "FAILED",
                "message", ex.getMessage()
            )
        );
    }
}
