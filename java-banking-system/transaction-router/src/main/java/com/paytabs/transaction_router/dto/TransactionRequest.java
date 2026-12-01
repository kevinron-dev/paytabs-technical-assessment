package com.paytabs.transaction_router.dto;

import java.math.BigDecimal;

public record TransactionRequest(
    String card_number,
    String pin,
    BigDecimal amount,
    String type
) {}
