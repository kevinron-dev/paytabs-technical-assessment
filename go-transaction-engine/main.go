package main

import (
	"encoding/json"
	"log"
	"net/http"

	"paytabs-go-engine/handlers"
	"paytabs-go-engine/services"
	"paytabs-go-engine/store"
)

func main() {
	cards := store.NewCardStore()
	logs := store.NewLogStore()

	cards.AddCard(
		"4123456789012345",
		"Customer One",
		"1234",
		100000,
		"ACTIVE",
	)

	cards.AddCard(
		"4567890123456789",
		"Customer Two",
		"5678",
		200000,
		"ACTIVE",
	)

	transactionService := services.NewTransactionService(cards, logs)

	transactionHandler := handlers.NewTransactionHandler(transactionService)
	cardHandler := handlers.NewCardHandler(cards, logs)

	mux := http.NewServeMux()

	mux.HandleFunc("GET /health", func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		json.NewEncoder(w).Encode(map[string]string{"status": "UP"})
	})

	mux.HandleFunc("POST /api/transaction", transactionHandler.Process)
	mux.HandleFunc("GET /api/card/balance/{cardNumber}", cardHandler.GetBalance)
	mux.HandleFunc("GET /api/card/transactions/{cardNumber}", cardHandler.GetTransactions)

	log.Println("Go Transaction Engine running on http://localhost:8082")
	log.Fatal(http.ListenAndServe("127.0.0.1:8082", mux))
}
