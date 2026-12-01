package com.paytabs.banking_engine.controller;

import com.paytabs.banking_engine.dto.*;
import com.paytabs.banking_engine.service.TransactionService;

import org.springframework.web.bind.annotation.*;

@RestController
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/process")
    public TransactionResponse process(
            @RequestBody TransactionRequest request) {

        return transactionService.process(request);
    }
}
