package handlers

import (
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"

	"paytabs-go-engine/models"
	"paytabs-go-engine/services"
	"paytabs-go-engine/store"
)

func setupTransactionHandler() *TransactionHandler {
	cards := store.NewCardStore()
	logs := store.NewLogStore()

	cards.AddCard(
		"4123456789012345",
		"Test Customer",
		"1234",
		100000,
		"ACTIVE",
	)

	service := services.NewTransactionService(cards, logs)
	return NewTransactionHandler(service)
}

func TestTransactionHandlerSuccess(t *testing.T) {
	handler := setupTransactionHandler()

	body := `{
		"cardNumber":"4123456789012345",
		"pin":"1234",
		"type":"withdraw",
		"amount":30000
	}`

	req := httptest.NewRequest(
		http.MethodPost,
		"/api/transaction",
		strings.NewReader(body),
	)
	rec := httptest.NewRecorder()

	handler.Process(rec, req)

	if rec.Code != http.StatusOK {
		t.Fatalf("Expected HTTP 200, got %d", rec.Code)
	}

	var response models.TransactionResponse
	if err := json.Unmarshal(rec.Body.Bytes(), &response); err != nil {
		t.Fatal(err)
	}

	if response.Status != "SUCCESS" || response.RespCode != "00" {
		t.Errorf("Expected SUCCESS/00, got %s/%s",
			response.Status, response.RespCode)
	}
}

func TestTransactionHandlerMissingPIN(t *testing.T) {
	handler := setupTransactionHandler()

	body := `{
		"cardNumber":"4123456789012345",
		"type":"withdraw",
		"amount":10000
	}`

	req := httptest.NewRequest(
		http.MethodPost,
		"/api/transaction",
		strings.NewReader(body),
	)
	rec := httptest.NewRecorder()

	handler.Process(rec, req)

	if rec.Code != http.StatusBadRequest {
		t.Errorf("Expected HTTP 400, got %d", rec.Code)
	}
}

func TestTransactionHandlerUnknownField(t *testing.T) {
	handler := setupTransactionHandler()

	body := `{
		"cardNumber":"4123456789012345",
		"pin":"1234",
		"type":"withdraw",
		"amount":10000,
		"unexpectedField":"test"
	}`

	req := httptest.NewRequest(
		http.MethodPost,
		"/api/transaction",
		strings.NewReader(body),
	)
	rec := httptest.NewRecorder()

	handler.Process(rec, req)

	if rec.Code != http.StatusBadRequest {
		t.Errorf("Expected HTTP 400, got %d", rec.Code)
	}
}

func TestTransactionHandlerInvalidPIN(t *testing.T) {
	handler := setupTransactionHandler()

	body := `{
		"cardNumber":"4123456789012345",
		"pin":"9999",
		"type":"withdraw",
		"amount":10000
	}`

	req := httptest.NewRequest(
		http.MethodPost,
		"/api/transaction",
		strings.NewReader(body),
	)
	rec := httptest.NewRecorder()

	handler.Process(rec, req)

	var response models.TransactionResponse
	if err := json.Unmarshal(rec.Body.Bytes(), &response); err != nil {
		t.Fatal(err)
	}

	if response.Status != "FAILED" || response.RespCode != "55" {
		t.Errorf("Expected FAILED/55, got %s/%s",
			response.Status, response.RespCode)
	}
}
