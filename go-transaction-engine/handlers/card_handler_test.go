package handlers

import (
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"testing"

	"paytabs-go-engine/models"
	"paytabs-go-engine/store"
)

func setupCardHandler() *CardHandler {
	cards := store.NewCardStore()
	logs := store.NewLogStore()

	cards.AddCard(
		"4123456789012345",
		"Test Customer",
		"1234",
		100000,
		"ACTIVE",
	)

	logs.AddLog(
		"4123456789012345",
		"withdraw",
		10000,
		"SUCCESS",
	)

	return NewCardHandler(cards, logs)
}

func TestGetBalanceSuccess(t *testing.T) {
	handler := setupCardHandler()

	mux := http.NewServeMux()
	mux.HandleFunc("GET /api/card/balance/{cardNumber}", handler.GetBalance)

	req := httptest.NewRequest(
		http.MethodGet,
		"/api/card/balance/4123456789012345",
		nil,
	)
	rec := httptest.NewRecorder()

	mux.ServeHTTP(rec, req)

	if rec.Code != http.StatusOK {
		t.Fatalf("Expected HTTP 200, got %d", rec.Code)
	}

	var result struct {
		CardNumber string `json:"cardNumber"`
		Balance    int64  `json:"balance"`
		Status     string `json:"status"`
	}

	if err := json.Unmarshal(rec.Body.Bytes(), &result); err != nil {
		t.Fatal(err)
	}

	if result.Balance != 100000 || result.Status != "ACTIVE" {
		t.Errorf("Unexpected card data: %+v", result)
	}
}

func TestGetBalanceMissingCard(t *testing.T) {
	handler := setupCardHandler()

	mux := http.NewServeMux()
	mux.HandleFunc("GET /api/card/balance/{cardNumber}", handler.GetBalance)

	req := httptest.NewRequest(
		http.MethodGet,
		"/api/card/balance/9999999999999999",
		nil,
	)
	rec := httptest.NewRecorder()

	mux.ServeHTTP(rec, req)

	if rec.Code != http.StatusNotFound {
		t.Errorf("Expected HTTP 404, got %d", rec.Code)
	}
}

func TestGetTransactionsSuccess(t *testing.T) {
	handler := setupCardHandler()

	mux := http.NewServeMux()
	mux.HandleFunc("GET /api/card/transactions/{cardNumber}", handler.GetTransactions)

	req := httptest.NewRequest(
		http.MethodGet,
		"/api/card/transactions/4123456789012345",
		nil,
	)
	rec := httptest.NewRecorder()

	mux.ServeHTTP(rec, req)

	if rec.Code != http.StatusOK {
		t.Fatalf("Expected HTTP 200, got %d", rec.Code)
	}

	var history []models.TransactionLog

	if err := json.Unmarshal(rec.Body.Bytes(), &history); err != nil {
		t.Fatal(err)
	}

	if len(history) != 1 {
		t.Fatalf("Expected 1 transaction, got %d", len(history))
	}

	if history[0].Amount != 10000 || history[0].Status != "SUCCESS" {
		t.Errorf("Unexpected transaction: %+v", history[0])
	}
}

func TestGetTransactionsMissingCard(t *testing.T) {
	handler := setupCardHandler()

	mux := http.NewServeMux()
	mux.HandleFunc("GET /api/card/transactions/{cardNumber}", handler.GetTransactions)

	req := httptest.NewRequest(
		http.MethodGet,
		"/api/card/transactions/9999999999999999",
		nil,
	)
	rec := httptest.NewRecorder()

	mux.ServeHTTP(rec, req)

	if rec.Code != http.StatusNotFound {
		t.Errorf("Expected HTTP 404, got %d", rec.Code)
	}
}
