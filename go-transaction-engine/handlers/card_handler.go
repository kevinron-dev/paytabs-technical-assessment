package handlers

import (
	"encoding/json"
	"net/http"

	"paytabs-go-engine/store"
)

type CardHandler struct {
	cards *store.CardStore
	logs  *store.LogStore
}

func NewCardHandler(
	cards *store.CardStore,
	logs *store.LogStore,
) *CardHandler {
	return &CardHandler{
		cards: cards,
		logs:  logs,
	}
}

func (h *CardHandler) GetBalance(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")

	cardNumber := r.PathValue("cardNumber")

	card, exists := h.cards.GetCard(cardNumber)
	if !exists {
		http.Error(w, `{"message":"Card not found"}`, http.StatusNotFound)
		return
	}

	json.NewEncoder(w).Encode(map[string]interface{}{
		"cardNumber": card.CardNumber,
		"balance":    card.Balance,
		"status":     card.Status,
	})
}

func (h *CardHandler) GetTransactions(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")

	cardNumber := r.PathValue("cardNumber")

	if _, exists := h.cards.GetCard(cardNumber); !exists {
		http.Error(w, `{"message":"Card not found"}`, http.StatusNotFound)
		return
	}

	json.NewEncoder(w).Encode(h.logs.GetCardLogs(cardNumber))
}
