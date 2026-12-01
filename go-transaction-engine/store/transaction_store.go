package store

import (
	"errors"
	"math"

	"paytabs-go-engine/security"
)

var (
	ErrCardNotFound      = errors.New("card not found")
	ErrInvalidPIN        = errors.New("invalid PIN")
	ErrCardBlocked       = errors.New("card is blocked")
	ErrInvalidAmount     = errors.New("amount must be positive")
	ErrInvalidType       = errors.New("unsupported transaction type")
	ErrInsufficientFunds = errors.New("insufficient balance")
	ErrBalanceOverflow   = errors.New("balance would overflow")
)

func (s *CardStore) ProcessTransaction(
	cardNumber string,
	pin string,
	transactionType string,
	amount int64,
) (int64, error) {
	s.mu.Lock()
	defer s.mu.Unlock()

	if amount <= 0 {
		return 0, ErrInvalidAmount
	}

	if transactionType != "withdraw" && transactionType != "topup" {
		return 0, ErrInvalidType
	}

	card, exists := s.cards[cardNumber]
	if !exists {
		return 0, ErrCardNotFound
	}

	if card.Status != "ACTIVE" {
		return 0, ErrCardBlocked
	}

	if !security.VerifyPIN(pin, card.PinHash) {
		return 0, ErrInvalidPIN
	}

	switch transactionType {
	case "withdraw":
		if card.Balance < amount {
			return card.Balance, ErrInsufficientFunds
		}
		card.Balance -= amount

	case "topup":
		if card.Balance > math.MaxInt64-amount {
			return card.Balance, ErrBalanceOverflow
		}
		card.Balance += amount
	}

	return card.Balance, nil
}
