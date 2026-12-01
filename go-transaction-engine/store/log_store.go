package store

import (
	"strconv"
	"sync"
	"time"

	"paytabs-go-engine/models"
)

type LogStore struct {
	mu     sync.RWMutex
	logs   []models.TransactionLog
	nextID uint64
}

func NewLogStore() *LogStore {
	return &LogStore{
		logs: make([]models.TransactionLog, 0),
	}
}

func (s *LogStore) AddLog(
	cardNumber string,
	transactionType string,
	amount int64,
	status string,
) models.TransactionLog {
	s.mu.Lock()
	defer s.mu.Unlock()

	s.nextID++

	log := models.TransactionLog{
		TransactionID: "TXN-" + strconv.FormatUint(s.nextID, 10),
		CardNumber:    cardNumber,
		Type:          transactionType,
		Amount:        amount,
		Status:        status,
		Timestamp:     time.Now().UTC(),
	}

	s.logs = append(s.logs, log)

	return log
}

func (s *LogStore) GetCardLogs(cardNumber string) []models.TransactionLog {
	s.mu.RLock()
	defer s.mu.RUnlock()

	result := make([]models.TransactionLog, 0)

	for _, log := range s.logs {
		if log.CardNumber == cardNumber {
			result = append(result, log)
		}
	}

	return result
}
