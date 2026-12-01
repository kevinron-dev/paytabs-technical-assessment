package store

import (
	"sync"
	"testing"
)

func TestAddAndRetrieveLogs(t *testing.T) {
	s := NewLogStore()

	first := s.AddLog("4123456789012345", "withdraw", 10000, "SUCCESS")
	second := s.AddLog("4123456789012345", "topup", 20000, "SUCCESS")
	s.AddLog("4567890123456789", "withdraw", 5000, "FAILED")

	if first.TransactionID != "TXN-1" {
		t.Errorf("Unexpected first ID: %s", first.TransactionID)
	}

	if second.TransactionID != "TXN-2" {
		t.Errorf("Unexpected second ID: %s", second.TransactionID)
	}

	logs := s.GetCardLogs("4123456789012345")

	if len(logs) != 2 {
		t.Fatalf("Expected 2 logs, got %d", len(logs))
	}

	if logs[0].Status != "SUCCESS" {
		t.Error("Expected successful transaction")
	}

	if logs[0].Timestamp.IsZero() {
		t.Error("Transaction timestamp must be set")
	}
}

func TestConcurrentLogging(t *testing.T) {
	s := NewLogStore()

	var wg sync.WaitGroup

	for i := 0; i < 100; i++ {
		wg.Add(1)

		go func() {
			defer wg.Done()
			s.AddLog("4123456789012345", "topup", 100, "SUCCESS")
		}()
	}

	wg.Wait()

	logs := s.GetCardLogs("4123456789012345")

	if len(logs) != 100 {
		t.Fatalf("Expected 100 logs, got %d", len(logs))
	}

	seen := make(map[string]bool)

	for _, log := range logs {
		if seen[log.TransactionID] {
			t.Fatalf("Duplicate transaction ID: %s", log.TransactionID)
		}
		seen[log.TransactionID] = true
	}
}
