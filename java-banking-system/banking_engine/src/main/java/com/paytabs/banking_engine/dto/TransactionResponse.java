package com.paytabs.banking_engine.dto;

import java.math.BigDecimal;

public record TransactionResponse(
    String status,
    String message,
    BigDecimal balance
) {}
