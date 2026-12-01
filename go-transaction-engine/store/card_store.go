package store

import (
	"sync"

	"paytabs-go-engine/models"
	"paytabs-go-engine/security"
)

type CardStore struct {
	mu    sync.RWMutex
	cards map[string]*models.Card
}

func NewCardStore() *CardStore {
	return &CardStore{
		cards: make(map[string]*models.Card),
	}
}

func (s *CardStore) AddCard(
	cardNumber string,
	cardHolder string,
	pin string,
	balance int64,
	status string,
) {
	s.mu.Lock()
	defer s.mu.Unlock()

	s.cards[cardNumber] = &models.Card{
		CardNumber: cardNumber,
		CardHolder: cardHolder,
		PinHash:    security.HashPIN(pin),
		Balance:    balance,
		Status:     status,
	}
}

func (s *CardStore) GetCard(cardNumber string) (*models.Card, bool) {
	s.mu.RLock()
	defer s.mu.RUnlock()

	card, exists := s.cards[cardNumber]
	if !exists {
		return nil, false
	}

	copy := *card
	return &copy, true
}
