package store

import "testing"

func TestAddAndGetCard(t *testing.T) {
	s := NewCardStore()

	s.AddCard(
		"4123456789012345",
		"Test Customer",
		"1234",
		100000,
		"ACTIVE",
	)

	card, exists := s.GetCard("4123456789012345")

	if !exists {
		t.Fatal("Expected card to exist")
	}

	if card.Balance != 100000 {
		t.Errorf("Expected balance 100000, got %d", card.Balance)
	}

	if card.PinHash == "1234" {
		t.Error("PIN must not be stored as plaintext")
	}
}

func TestMissingCard(t *testing.T) {
	s := NewCardStore()

	_, exists := s.GetCard("9999999999999999")

	if exists {
		t.Error("Unknown card should not exist")
	}
}

func TestGetCardReturnsCopy(t *testing.T) {
	s := NewCardStore()
	s.AddCard("4123456789012345", "Test", "1234", 100000, "ACTIVE")

	card, _ := s.GetCard("4123456789012345")
	card.Balance = 0

	original, _ := s.GetCard("4123456789012345")

	if original.Balance != 100000 {
		t.Error("Modifying a returned card must not change stored balance")
	}
}
