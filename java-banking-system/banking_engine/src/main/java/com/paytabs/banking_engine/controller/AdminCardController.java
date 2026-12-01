
package com.paytabs.banking_engine.controller;

import com.paytabs.banking_engine.model.Card;
import com.paytabs.banking_engine.repository.CardRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/cards")
public class AdminCardController {

    private final CardRepository cardRepository;

    public AdminCardController(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getCards() {
        return cardRepository.findAll()
            .stream()
            .map(card -> Map.<String, Object>of(
                "cardId", card.getCardId(),
                "cardNumber", card.getMaskedCardNumber(),
                "cardHolder", card.getCardHolder(),
                "status", card.getStatus()
            ))
            .toList();
    }

    @PutMapping("/{cardId}/block")
    public ResponseEntity<?> blockCard(
            @PathVariable String cardId) {

        return updateStatus(cardId, "BLOCKED");
    }

    @PutMapping("/{cardId}/unblock")
    public ResponseEntity<?> unblockCard(
            @PathVariable String cardId) {

        return updateStatus(cardId, "ACTIVE");
    }

    private ResponseEntity<?> updateStatus(
            String cardId,
            String status) {

        Card card = cardRepository
            .findById(cardId)
            .orElse(null);

        if (card == null) {
            return ResponseEntity.notFound().build();
        }

        card.setStatus(status);
        cardRepository.save(card);

        return ResponseEntity.ok(Map.of(
            "message", "Card status updated",
            "status", status
        ));
    }
}
