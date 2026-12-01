# Go Transaction Processing Engine

## Overview

A REST-based, in-memory transaction processing engine developed in Go for the PayTabs technical assessment.

The application supports card validation, SHA-256 PIN hashing, withdrawals, balance top-ups, transaction logging, and card balance and transaction history retrieval.

## Technology Stack

- Go 1.27.4
- Standard library `net/http`
- SHA-256 hashing using `crypto/sha256`
- Thread synchronization using `sync.Mutex` and `sync.RWMutex`
- In-memory card and transaction storage
- Automated testing using Go's `testing` and `httptest` packages

## Project Structure

```text
go-transaction-engine/
├── handlers/
│   ├── card_handler.go
│   ├── transaction_handler.go
│   └── *_test.go
├── models/
│   ├── card.go
│   └── transactions.go
├── security/
│   ├── pin.go
│   └── pin_test.go
├── services/
│   ├── transaction_service.go
│   └── transaction_service_test.go
├── store/
│   ├── card_store.go
│   ├── transaction_store.go
│   ├── log_store.go
│   └── *_test.go
├── go.mod
├── main.go
└── README.md
```

## Running the Application

Requirements: Go 1.27.4 or a compatible version.

From the `go-transaction-engine` directory:

```bash
go run .
```

The API starts at:

`http://localhost:8082`

The server listens on `127.0.0.1` for local development.

## Demo Cards

| Card Number | PIN | Initial Balance | Status |
|---|---|---|---|
| 4123456789012345 | 1234 | ₹1,000 | ACTIVE |
| 4567890123456789 | 5678 | ₹2,000 | ACTIVE |

Balances and transaction amounts are stored as integer paise.

For example, `30000` represents ₹300.

Demo PINs are hashed before storage. Plaintext PINs are not stored in card records or transaction logs.

## API Endpoints

### Health Check

`GET /health`

Response:

```json
{"status":"UP"}
```

### Process Transaction

`POST /api/transaction`

Example withdrawal request:

```json
{
  "cardNumber": "4123456789012345",
  "pin": "1234",
  "type": "withdraw",
  "amount": 30000
}
```

Successful response:

```json
{
  "status": "SUCCESS",
  "respCode": "00",
  "message": "Transaction approved"
}
```

Supported transaction types:

- `withdraw`
- `topup`

### Retrieve Balance

`GET /api/card/balance/4123456789012345`

Example response before any transactions:

```json
{
  "cardNumber": "4123456789012345",
  "balance": 100000,
  "status": "ACTIVE"
}
```

### Retrieve Transaction History

`GET /api/card/transactions/4123456789012345`

Returns a JSON array containing transaction IDs, card numbers, transaction types, amounts, statuses, and UTC timestamps.

## API Testing Using cURL

Start the server:

```bash
go run .
```

### 1. Check Card Balance

```bash
curl http://localhost:8082/api/card/balance/4123456789012345
```

### 2. Process a Withdrawal

```bash
curl -X POST http://localhost:8082/api/transaction \
  -H "Content-Type: application/json" \
  -d '{"cardNumber":"4123456789012345","pin":"1234","type":"withdraw","amount":30000}'
```

### 3. View Transaction History

```bash
curl http://localhost:8082/api/card/transactions/4123456789012345
```

### 4. Test an Invalid PIN

```bash
curl -X POST http://localhost:8082/api/transaction \
  -H "Content-Type: application/json" \
  -d '{"cardNumber":"4123456789012345","pin":"9999","type":"withdraw","amount":10000}'
```

Expected response code: `55` (Invalid PIN).

**Note:** Amounts are expressed in paise. These examples use Bash syntax.

## Transaction Response Codes

| Code | Meaning |
|---|---|
| 00 | Transaction approved |
| 12 | Unsupported transaction type |
| 13 | Invalid amount |
| 14 | Card not found |
| 51 | Insufficient balance |
| 55 | Invalid PIN |
| 57 | Card blocked |
| 61 | Balance limit exceeded |
| 96 | Processing error |

Malformed JSON requests return HTTP 400 with response code `30`.

Business-level transaction declines currently return HTTP 200 with a `FAILED` transaction status.

## Security and Concurrency

- PINs are hashed using SHA-256.
- PIN comparisons use constant-time comparison.
- PINs are excluded from JSON card responses and transaction logs.
- Card balances are protected using mutexes.
- Transaction processing and logging are serialized through a service-level mutex.
- Card lookups return copies rather than pointers to mutable internal records.
- Request bodies are limited to 1 KB.
- Unknown JSON fields and malformed request bodies are rejected.

## Testing

Run the complete automated test suite:

```bash
go test ./... -count=1
```

Repeat the concurrency and service tests:

```bash
go test ./services ./store -count=100
```

The project includes 25 automated tests covering card storage, PIN hashing, transaction processing, concurrency, logging, and REST handlers.

## Limitations

This is a technical assessment prototype, not a production payment platform.

- Data is stored in memory and resets when the application restarts.
- Demo cards and credentials are hardcoded.
- SHA-256 PIN hashing is implemented for the assessment; production systems require a stronger credential-management design.
- The API does not implement authentication or authorization.
- Card numbers are stored and returned in plaintext for demonstration purposes.
- The service-level mutex coordinates operations within one service instance, not across multiple application instances.
- Transaction logs are not durable.
- No database, external payment network, or real banking system is connected.

The server is intended for local demonstration only and must not be exposed publicly without additional security controls.
