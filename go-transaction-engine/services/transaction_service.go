package services

import (
	"errors"

	"paytabs-go-engine/models"
	"paytabs-go-engine/store"
)

type TransactionService struct {
	cards *store.CardStore
	logs  *store.LogStore
}

func NewTransactionService(
	cards *store.CardStore,
	logs *store.LogStore,
) *TransactionService {
	return &TransactionService{
		cards: cards,
		logs:  logs,
	}
}

func (s *TransactionService) Process(
	req models.TransactionRequest,
) models.TransactionResponse {
	_, err := s.cards.ProcessTransaction(
		req.CardNumber,
		req.Pin,
		req.Type,
		req.Amount,
	)

	status := "SUCCESS"
	respCode := "00"
	message := "Transaction approved"

	if err != nil {
		status = "FAILED"

		switch {
		case errors.Is(err, store.ErrCardNotFound):
			respCode = "14"
			message = "Card not found"

		case errors.Is(err, store.ErrInvalidPIN):
			respCode = "55"
			message = "Invalid PIN"

		case errors.Is(err, store.ErrCardBlocked):
			respCode = "57"
			message = "Card is blocked"

		case errors.Is(err, store.ErrInsufficientFunds):
			respCode = "51"
			message = "Insufficient balance"

		case errors.Is(err, store.ErrInvalidAmount):
			respCode = "13"
			message = "Amount must be positive"

		case errors.Is(err, store.ErrInvalidType):
			respCode = "12"
			message = "Unsupported transaction type"

		case errors.Is(err, store.ErrBalanceOverflow):
			respCode = "61"
			message = "Balance limit exceeded"

		default:
			respCode = "96"
			message = "Transaction processing error"
		}
	}

	s.logs.AddLog(
		req.CardNumber,
		req.Type,
		req.Amount,
		status,
	)

	return models.TransactionResponse{
		Status:   status,
		RespCode: respCode,
		Message:  message,
	}
}
