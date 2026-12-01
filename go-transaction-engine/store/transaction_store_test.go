package store

import (
	"errors"
	"sync"
	"testing"
)

func TestSuccessfulWithdrawal(t *testing.T) {
	s := NewCardStore()
	s.AddCard("4123456789012345", "Customer", "1234", 100000, "ACTIVE")

	balance, err := s.ProcessTransaction(
		"4123456789012345", "1234", "withdraw", 30000,
	)

	if err != nil || balance != 70000 {
		t.Fatalf("Expected balance 70000, got %d, error: %v", balance, err)
	}
}

func TestSuccessfulTopup(t *testing.T) {
	s := NewCardStore()
	s.AddCard("4123456789012345", "Customer", "1234", 100000, "ACTIVE")

	balance, err := s.ProcessTransaction(
		"4123456789012345", "1234", "topup", 50000,
	)

	if err != nil || balance != 150000 {
		t.Fatalf("Expected balance 150000, got %d, error: %v", balance, err)
	}
}

func TestInvalidPINTransaction(t *testing.T) {
	s := NewCardStore()
	s.AddCard("4123456789012345", "Customer", "1234", 100000, "ACTIVE")

	_, err := s.ProcessTransaction(
		"4123456789012345", "9999", "withdraw", 10000,
	)

	if !errors.Is(err, ErrInvalidPIN) {
		t.Fatalf("Expected invalid PIN error, got %v", err)
	}
}

func TestInsufficientFunds(t *testing.T) {
	s := NewCardStore()
	s.AddCard("4123456789012345", "Customer", "1234", 100000, "ACTIVE")

	_, err := s.ProcessTransaction(
		"4123456789012345", "1234", "withdraw", 200000,
	)

	if !errors.Is(err, ErrInsufficientFunds) {
		t.Fatalf("Expected insufficient funds, got %v", err)
	}
}

func TestBlockedCard(t *testing.T) {
	s := NewCardStore()
	s.AddCard("4123456789012345", "Customer", "1234", 100000, "BLOCKED")

	_, err := s.ProcessTransaction(
		"4123456789012345", "1234", "withdraw", 10000,
	)

	if !errors.Is(err, ErrCardBlocked) {
		t.Fatalf("Expected blocked card error, got %v", err)
	}
}

func TestConcurrentWithdrawals(t *testing.T) {
	s := NewCardStore()
	s.AddCard("4123456789012345", "Customer", "1234", 100000, "ACTIVE")

	var wg sync.WaitGroup
	results := make(chan error, 2)

	for i := 0; i < 2; i++ {
		wg.Add(1)
		go func() {
			defer wg.Done()
			_, err := s.ProcessTransaction(
				"4123456789012345", "1234", "withdraw", 80000,
			)
			results <- err
		}()
	}

	wg.Wait()
	close(results)

	successes := 0
	failures := 0

	for err := range results {
		if err == nil {
			successes++
		} else if errors.Is(err, ErrInsufficientFunds) {
			failures++
		} else {
			t.Fatalf("Unexpected error: %v", err)
		}
	}

	if successes != 1 || failures != 1 {
		t.Fatalf(
			"Expected one success and one insufficient-funds failure; got %d successes, %d failures",
			successes, failures,
		)
	}

	card, _ := s.GetCard("4123456789012345")
	if card.Balance != 20000 {
		t.Fatalf("Expected final balance 20000, got %d", card.Balance)
	}
}
