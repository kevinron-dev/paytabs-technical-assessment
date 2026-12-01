package com.paytabs.banking_engine.dto;

import java.math.BigDecimal;

public record TopUpRequest(
    BigDecimal amount
) {}
