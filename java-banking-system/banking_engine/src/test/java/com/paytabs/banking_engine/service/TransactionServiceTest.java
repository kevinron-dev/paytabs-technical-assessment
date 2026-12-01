
package com.paytabs.banking_engine.service;

import com.paytabs.banking_engine.dto.TransactionRequest;
import com.paytabs.banking_engine.dto.TransactionResponse;
import com.paytabs.banking_engine.model.Card;
import com.paytabs.banking_engine.repository.CardRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransactionLogService logService;

    @Mock
    private CardSecurityService cardSecurity;

    @InjectMocks
    private TransactionService transactionService;

    private Card card;

    private static final String CARD_NUMBER =
            "4123456789012345";

    private static final String CARD_ID =
            "test-card-hmac-id";

    @BeforeEach
    void setUp() throws Exception {

        card = new Card(
                CARD_ID,
                CARD_NUMBER.substring(CARD_NUMBER.length() - 4),
                "Test Customer",
                hashPin("1234"),
                new BigDecimal("1000.00"),
                "ACTIVE"
        );
    }

    private String hashPin(String pin) throws Exception {
        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        return HexFormat.of().formatHex(
                digest.digest(
                        pin.getBytes(StandardCharsets.UTF_8)
                )
        );
    }

    private void mockCardLookup() {

        when(cardSecurity.generateCardId(CARD_NUMBER))
                .thenReturn(CARD_ID);

        when(cardRepository.findById(CARD_ID))
                .thenReturn(Optional.of(card));
    }

    @Test
    void validWithdrawalShouldSucceed() {

        mockCardLookup();

        TransactionRequest request = new TransactionRequest(
                CARD_NUMBER,
                "1234",
                new BigDecimal("200.00"),
                "withdraw"
        );

        TransactionResponse response =
                transactionService.process(request);

        assertEquals("SUCCESS", response.status());

        assertEquals(
                0,
                new BigDecimal("800.00")
                        .compareTo(card.getBalance())
        );

        verify(cardRepository).save(card);

        verify(logService).save(
                eq(CARD_ID),
                eq(new BigDecimal("200.00")),
                eq("withdraw"),
                eq("SUCCESS"),
                anyString()
        );
    }

    @Test
    void incorrectPinShouldFail() {

        mockCardLookup();

        TransactionRequest request = new TransactionRequest(
                CARD_NUMBER,
                "9999",
                new BigDecimal("100.00"),
                "withdraw"
        );

        TransactionResponse response =
                transactionService.process(request);

        assertEquals("FAILED", response.status());
        assertEquals("Invalid PIN", response.message());

        assertEquals(
                0,
                new BigDecimal("1000.00")
                        .compareTo(card.getBalance())
        );

        verify(cardRepository, never())
                .save(any(Card.class));
    }

    @Test
    void insufficientBalanceShouldFail() {

        mockCardLookup();

        TransactionRequest request = new TransactionRequest(
                CARD_NUMBER,
                "1234",
                new BigDecimal("2000.00"),
                "withdraw"
        );

        TransactionResponse response =
                transactionService.process(request);

        assertEquals("FAILED", response.status());

        assertEquals(
                "Insufficient balance",
                response.message()
        );

        verify(cardRepository, never())
                .save(any(Card.class));
    }

    @Test
    void blockedCardShouldFail() {

        card.setStatus("BLOCKED");

        mockCardLookup();

        TransactionRequest request = new TransactionRequest(
                CARD_NUMBER,
                "1234",
                new BigDecimal("100.00"),
                "withdraw"
        );

        TransactionResponse response =
                transactionService.process(request);

        assertEquals("FAILED", response.status());
        assertEquals("Card is blocked", response.message());

        verify(cardRepository, never())
                .save(any(Card.class));
    }

    @Test
    void negativeAmountShouldFail() {

        when(cardSecurity.generateCardId(CARD_NUMBER))
                .thenReturn(CARD_ID);

        TransactionRequest request = new TransactionRequest(
                CARD_NUMBER,
                "1234",
                new BigDecimal("-100.00"),
                "withdraw"
        );

        TransactionResponse response =
                transactionService.process(request);

        assertEquals("FAILED", response.status());
        assertEquals("Invalid amount", response.message());

        verify(cardRepository, never())
                .save(any(Card.class));

        verify(cardRepository, never())
                .findById(anyString());
    }

    @Test
    void validTopUpShouldIncreaseBalance() {

        mockCardLookup();

        TransactionRequest request = new TransactionRequest(
                CARD_NUMBER,
                "1234",
                new BigDecimal("500.00"),
                "topup"
        );

        TransactionResponse response =
                transactionService.process(request);

        assertEquals("SUCCESS", response.status());

        assertEquals(
                0,
                new BigDecimal("1500.00")
                        .compareTo(card.getBalance())
        );

        verify(cardRepository).save(card);

        verify(logService).save(
                eq(CARD_ID),
                eq(new BigDecimal("500.00")),
                eq("topup"),
                eq("SUCCESS"),
                anyString()
        );
    }

    @Test
    void invalidCardShouldFail() {

        when(cardSecurity.generateCardId(CARD_NUMBER))
                .thenReturn(CARD_ID);

        when(cardRepository.findById(CARD_ID))
                .thenReturn(Optional.empty());

        TransactionRequest request = new TransactionRequest(
                CARD_NUMBER,
                "1234",
                new BigDecimal("100.00"),
                "withdraw"
        );

        TransactionResponse response =
                transactionService.process(request);

        assertEquals("FAILED", response.status());
        assertEquals("Invalid card", response.message());

        verify(cardRepository, never())
                .save(any(Card.class));
    }
}
