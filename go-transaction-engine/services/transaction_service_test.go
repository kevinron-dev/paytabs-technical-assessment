package services

import (
	"testing"

	"paytabs-go-engine/models"
	"paytabs-go-engine/store"
)

func TestTransactionServiceSuccess(t *testing.T) {
	cards := store.NewCardStore()
	logs := store.NewLogStore()

	cards.AddCard(
		"4123456789012345",
		"Test Customer",
		"1234",
		100000,
		"ACTIVE",
	)

	service := NewTransactionService(cards, logs)

	response := service.Process(models.TransactionRequest{
		CardNumber: "4123456789012345",
		Pin:        "1234",
		Type:       "withdraw",
		Amount:     30000,
	})

	if response.Status != "SUCCESS" {
		t.Fatalf("Expected SUCCESS, got %s", response.Status)
	}

	if response.RespCode != "00" {
		t.Errorf("Expected response code 00, got %s", response.RespCode)
	}

	card, _ := cards.GetCard("4123456789012345")

	if card.Balance != 70000 {
		t.Errorf("Expected balance 70000, got %d", card.Balance)
	}

	history := logs.GetCardLogs("4123456789012345")

	if len(history) != 1 {
		t.Fatalf("Expected 1 transaction log, got %d", len(history))
	}

	if history[0].Status != "SUCCESS" {
		t.Errorf("Expected SUCCESS log, got %s", history[0].Status)
	}
}

func TestTransactionServiceInvalidPIN(t *testing.T) {
	cards := store.NewCardStore()
	logs := store.NewLogStore()

	cards.AddCard(
		"4123456789012345",
		"Test Customer",
		"1234",
		100000,
		"ACTIVE",
	)

	service := NewTransactionService(cards, logs)

	response := service.Process(models.TransactionRequest{
		CardNumber: "4123456789012345",
		Pin:        "9999",
		Type:       "withdraw",
		Amount:     10000,
	})

	if response.Status != "FAILED" || response.RespCode != "55" {
		t.Fatalf("Expected FAILED/55, got %s/%s",
			response.Status, response.RespCode)
	}

	card, _ := cards.GetCard("4123456789012345")

	if card.Balance != 100000 {
		t.Error("Invalid PIN must not change balance")
	}

	history := logs.GetCardLogs("4123456789012345")

	if len(history) != 1 || history[0].Status != "FAILED" {
		t.Fatal("Failed transaction must be recorded")
	}
}

func TestTransactionServiceInsufficientFunds(t *testing.T) {
	cards := store.NewCardStore()
	logs := store.NewLogStore()

	cards.AddCard(
		"4123456789012345",
		"Test Customer",
		"1234",
		100000,
		"ACTIVE",
	)

	service := NewTransactionService(cards, logs)

	response := service.Process(models.TransactionRequest{
		CardNumber: "4123456789012345",
		Pin:        "1234",
		Type:       "withdraw",
		Amount:     200000,
	})

	if response.Status != "FAILED" || response.RespCode != "51" {
		t.Fatalf("Expected FAILED/51, got %s/%s",
			response.Status, response.RespCode)
	}

	history := logs.GetCardLogs("4123456789012345")

	if len(history) != 1 || history[0].Status != "FAILED" {
		t.Fatal("Insufficient-funds transaction must be logged")
	}
}

func TestTransactionServiceTopup(t *testing.T) {
	cards := store.NewCardStore()
	logs := store.NewLogStore()

	cards.AddCard(
		"4123456789012345",
		"Test Customer",
		"1234",
		100000,
		"ACTIVE",
	)

	service := NewTransactionService(cards, logs)

	response := service.Process(models.TransactionRequest{
		CardNumber: "4123456789012345",
		Pin:        "1234",
		Type:       "topup",
		Amount:     50000,
	})

	if response.Status != "SUCCESS" {
		t.Fatalf("Expected SUCCESS, got %s", response.Status)
	}

	card, _ := cards.GetCard("4123456789012345")

	if card.Balance != 150000 {
		t.Errorf("Expected balance 150000, got %d", card.Balance)
	}

	history := logs.GetCardLogs("4123456789012345")

	if len(history) != 1 || history[0].Status != "SUCCESS" {
		t.Fatal("Successful topup must be logged")
	}
}
