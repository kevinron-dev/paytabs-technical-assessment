# Java Banking System — PayTabs Assessment

## Overview

This project is a proof-of-concept banking transaction system
developed for the PayTabs technical assessment.

It consists of two interconnected Spring Boot services and
a React frontend with role-based customer and administrator views.

## Technology Stack

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- H2 Database
- React
- Vite
- Maven

## Project Structure

- banking_engine/ — Card validation, PIN verification,
  balance processing, transaction logs, and administration
- transaction-router/ — Transaction request validation,
  card-range routing, and declined-transaction auditing
- banking-frontend/ — Customer and Super Admin dashboards

## Architecture

React Frontend (Port 5173)
    |
    +-- /transaction --> Transaction Router (Port 8080)
    |                         |
    |                         +--> Banking Engine (Port 8081)
    |
    +-- /api ----------------> Banking Engine (Port 8081)

The Transaction Router forwards supported card ranges
(starting with 4) to Banking Engine.

Unsupported card ranges are declined. Valid unsupported-range
audit events are sent to Banking Engine.

## Prerequisites

- Java 21
- Node.js and npm
- PowerShell (for the Windows commands below)

## Running Banking Engine

Open PowerShell inside banking_engine/.

Set a local HMAC key:

```powershell
$keyBytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($keyBytes)
$rng.Dispose()

$env:BANKING_CARD_HMAC_KEY = [Convert]::ToBase64String($keyBytes)
```

Start Banking Engine:

```powershell
.\mvnw.cmd spring-boot:run
```

Banking Engine runs at http://localhost:8081.

## Running Transaction Router

Open a second PowerShell terminal inside transaction-router/.

Set the demo service credentials:

```powershell
$env:BANKING_ENGINE_USERNAME = "router-service"
$env:BANKING_ENGINE_PASSWORD = "Router@123"
```

Start Transaction Router:

```powershell
.\mvnw.cmd spring-boot:run
```

Transaction Router runs at http://localhost:8080.

## Running React Frontend

Open a third terminal inside banking-frontend/.

```powershell
npm install
npm run dev
```

Open http://localhost:5173.

## Demo Accounts

| Role | Username | Password |
|------|----------|----------|
| Super Admin | admin | Admin@123 |
| Customer | customer1 | Customer1@123 |
| Customer | customer2 | Customer2@123 |

Demo card details:

| Customer | Card Number | PIN | Initial Balance |
|----------|-------------|-----|-----------------|
| customer1 | 4123456789012345 | 1234 | 1000 |
| customer2 | 4567890123456789 | 5678 | 2000 |

These credentials and card details are for local demonstration only.
Do not use real payment card details or production credentials.

## API Endpoints

### Transaction Router

POST /transaction

Request:

```json
{
  "card_number": "4123456789012345",
  "pin": "1234",
  "amount": 100,
  "type": "withdraw"
}
```

Supported transaction types:
- withdraw
- topup

The endpoint requires customer authentication.

### Banking Engine

POST /process
- Internal transaction processing
- Requires service-role authentication

GET /api/customer/balance
- Returns the authenticated customer's balance

GET /api/customer/transactions
- Returns the authenticated customer's transaction history

GET /api/transactions
- Returns all transaction history
- Super Admin only

GET /api/admin/cards
- Lists cards for administration
- Super Admin only

PUT /api/admin/cards/{cardId}/block
- Blocks a card
- Super Admin only

PUT /api/admin/cards/{cardId}/unblock
- Unblocks a card
- Super Admin only

POST /internal/transaction-declines
- Internal audit endpoint
- Requires service-role authentication

## Example API Requests

### Successful Withdrawal

```powershell
$pair = "customer1:Customer1@123"
$encoded = [Convert]::ToBase64String(
    [Text.Encoding]::ASCII.GetBytes($pair)
)

$headers = @{
    Authorization = "Basic $encoded"
}

$body = @{
    card_number = "4123456789012345"
    pin = "1234"
    amount = 100
    type = "withdraw"
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8080/transaction" `
    -Method POST `
    -Headers $headers `
    -ContentType "application/json" `
    -Body $body
```

### Top-up

Change the request type to "topup" and provide a positive amount.

### Invalid PIN

Submit a transaction with an incorrect PIN.
The Banking Engine should decline the transaction.

### Insufficient Balance

Submit a withdrawal larger than the available balance.
The Banking Engine should decline the transaction.

### Unsupported Card Range

The Transaction Router rejects card numbers that do not
start with 4.

An unsupported card must also satisfy the request validation
and applicable customer authorization checks.

## Automated Tests

Run Banking Engine tests:

```powershell
cd banking_engine
.\mvnw.cmd test
```

Run Transaction Router tests:

```powershell
cd transaction-router
.\mvnw.cmd test
```

The Router integration test requires Banking Engine to be
running on port 8081.

## Security

- PINs are stored as SHA-256 hashes.
- Card identifiers are generated using HMAC-SHA256.
- Transaction history exposes masked card numbers.
- Banking Engine internal processing requires service authentication.
- Customer and administrator endpoints are role-restricted.
- Service credentials and the HMAC key are configured through
  environment variables.

This is a demonstration system, not a production-ready or
PCI DSS-certified payment platform.

## Limitations

- H2 uses an in-memory database.
- Restarting Banking Engine resets demo balances and history.
- Demo accounts and cards are seeded for assessment testing.
- Services communicate over local HTTP.
- The system is intended for local demonstration.
```
