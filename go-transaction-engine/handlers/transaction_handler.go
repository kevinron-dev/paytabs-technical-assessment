package handlers

import (
	"encoding/json"
	"io"
	"net/http"

	"paytabs-go-engine/models"
	"paytabs-go-engine/services"
)

type TransactionHandler struct {
	service *services.TransactionService
}

func NewTransactionHandler(
	service *services.TransactionService,
) *TransactionHandler {
	return &TransactionHandler{service: service}
}

func (h *TransactionHandler) Process(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")

	// Limit request bodies to 1 KB.
	r.Body = http.MaxBytesReader(w, r.Body, 1024)

	var req models.TransactionRequest

	decoder := json.NewDecoder(r.Body)
	decoder.DisallowUnknownFields()

	if err := decoder.Decode(&req); err != nil {
		http.Error(w,
			`{"status":"FAILED","respCode":"30","message":"Invalid JSON request"}`,
			http.StatusBadRequest)
		return
	}

	// Reject trailing JSON or unexpected content.
	var extra interface{}
	if err := decoder.Decode(&extra); err != io.EOF {
		http.Error(w,
			`{"status":"FAILED","respCode":"30","message":"Unexpected content after JSON"}`,
			http.StatusBadRequest)
		return
	}

	// Reject null or missing required fields.
	if req.CardNumber == "" || req.Pin == "" || req.Type == "" {
		http.Error(w,
			`{"status":"FAILED","respCode":"30","message":"Missing required fields"}`,
			http.StatusBadRequest)
		return
	}

	response := h.service.Process(req)

	json.NewEncoder(w).Encode(response)
}
