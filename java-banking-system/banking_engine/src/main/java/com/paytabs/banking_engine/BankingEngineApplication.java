package com.paytabs.banking_engine;

import com.paytabs.banking_engine.model.Card;
import com.paytabs.banking_engine.repository.CardRepository;
import com.paytabs.banking_engine.service.CardSecurityService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@SpringBootApplication
public class BankingEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingEngineApplication.class, args);
    }

    @Bean
    CommandLineRunner loadData(
            CardRepository repository,
            CardSecurityService cardSecurity) {

        return args -> {

            String firstNumber = "4123456789012345";
            String secondNumber = "4567890123456789";

            Card firstCard = new Card(
                cardSecurity.generateCardId(firstNumber),
                firstNumber.substring(firstNumber.length() - 4),
                "John Doe",
                hashPin("1234"),
                new BigDecimal("1000.00"),
                "ACTIVE"
            );

            Card secondCard = new Card(
                cardSecurity.generateCardId(secondNumber),
                secondNumber.substring(secondNumber.length() - 4),
                "Jane Doe",
                hashPin("5678"),
                new BigDecimal("2000.00"),
                "ACTIVE"
            );

            repository.save(firstCard);
            repository.save(secondCard);

            System.out.println(
                "Two sample cards initialized securely"
            );
        };
    }

    private String hashPin(String pin) {
        try {
            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                pin.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                "PIN hashing failed", e
            );
        }
    }
}
