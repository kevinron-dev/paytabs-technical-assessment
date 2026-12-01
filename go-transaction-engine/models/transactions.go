package models

import "time"

type TransactionRequest struct {
	CardNumber string `json:"cardNumber"`
	Pin        string `json:"pin"`
	Type       string `json:"type"`
	Amount     int64  `json:"amount"`
}

type TransactionResponse struct {
	Status   string `json:"status"`
	RespCode string `json:"respCode"`
	Message  string `json:"message"`
}

type TransactionLog struct {
	TransactionID string    `json:"transactionId"`
	CardNumber    string    `json:"cardNumber"`
	Type          string    `json:"type"`
	Amount        int64     `json:"amount"`
	Status        string    `json:"status"`
	Timestamp     time.Time `json:"timestamp"`
}
