
import { useEffect, useState } from "react";
import { apiRequest } from "../services/api";

export default function CustomerDashboard({ credentials }) {
  const [account, setAccount] = useState(null);
  const [transactions, setTransactions] = useState([]);

  const [transactionType, setTransactionType] = useState("topup");
  const [cardNumber, setCardNumber] = useState("");
  const [amount, setAmount] = useState("");
  const [pin, setPin] = useState("");

  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  async function loadData() {
    try {
      const [balance, history] = await Promise.all([
        apiRequest("/api/customer/balance", credentials),
        apiRequest("/api/customer/transactions", credentials)
      ]);

      setAccount(balance);
      setTransactions(history);
      setError("");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, [credentials]);

  async function handleTransaction(event) {
    event.preventDefault();

    setError("");
    setMessage("");

    const enteredCard = cardNumber.trim();
    const value = Number(amount);

    // Validate card number format
    if (!/^\d{16}$/.test(enteredCard)) {
      setError("Enter a valid 16-digit card number.");
      return;
    }

    // Validate transaction amount
    if (!Number.isFinite(value) || value <= 0) {
      setError("Enter a valid positive amount.");
      return;
    }

    // Validate PIN
    if (!pin.trim()) {
      setError("Enter your transaction PIN.");
      return;
    }

    // Card range and ownership are validated by the backend.
    setSubmitting(true);

    try {
      const result = await apiRequest(
        "/transaction",
        credentials,
        {
          method: "POST",
          body: JSON.stringify({
            card_number: enteredCard,
            pin: pin,
            amount: value,
            type: transactionType
          })
        }
      );

      if (result.status !== "SUCCESS") {
        setError(result.message || "Transaction declined.");
        return;
      }

      setMessage(
        result.message ||
          (transactionType === "topup"
            ? "Top-up successful."
            : "Withdrawal successful.")
      );

      setCardNumber("");
      setAmount("");

      await loadData();
    } catch (err) {
      setError(err.message || "Transaction failed.");
    } finally {
      setPin("");
      setSubmitting(false);
    }
  }

  return (
    <div className="container py-4">
      <h3 className="mb-4">Customer Dashboard</h3>

      {error && (
        <div className="alert alert-danger">
          {error}
        </div>
      )}

      {message && (
        <div className="alert alert-success">
          {message}
        </div>
      )}

      {loading && (
        <p>Loading account details...</p>
      )}

      {/* Account Balance */}
      {account && (
        <div className="card shadow-sm mb-4">
          <div className="card-body">
            <p className="text-muted mb-1">
              Available Balance
            </p>

            <h2>
              ₹{Number(account.balance).toFixed(2)}
            </h2>

            <p className="mb-0">
              Card: {account.cardNumber}
            </p>

            <small>
              Status: {account.status}
            </small>
          </div>
        </div>
      )}

      {/* Transaction Form */}
      <div className="card shadow-sm mb-4">
        <div className="card-body">
          <h5 className="mb-3">New Transaction</h5>

          <form onSubmit={handleTransaction}>

            {/* Card Number */}
            <div className="mb-3">
              <label
                htmlFor="cardNumber"
                className="form-label"
              >
                Card Number
              </label>

              <input
                id="cardNumber"
                type="text"
                className="form-control"
                placeholder="Enter your 16-digit card number"
                value={cardNumber}
                onChange={(e) =>
                  setCardNumber(
                    e.target.value
                      .replace(/\D/g, "")
                      .slice(0, 16)
                  )
                }
                inputMode="numeric"
                maxLength={16}
                autoComplete="off"
                disabled={submitting}
                required
              />
            </div>

            {/* Transaction Type */}
            <div className="mb-3">
              <label
                htmlFor="transactionType"
                className="form-label"
              >
                Transaction Type
              </label>

              <select
                id="transactionType"
                className="form-select"
                value={transactionType}
                onChange={(e) =>
                  setTransactionType(e.target.value)
                }
                disabled={submitting}
              >
                <option value="topup">Top Up</option>
                <option value="withdraw">Withdraw</option>
              </select>
            </div>

            {/* Amount */}
            <div className="mb-3">
              <label
                htmlFor="amount"
                className="form-label"
              >
                Amount (₹)
              </label>

              <input
                id="amount"
                type="number"
                className="form-control"
                placeholder="Enter amount"
                min="0.01"
                step="0.01"
                value={amount}
                onChange={(e) =>
                  setAmount(e.target.value)
                }
                disabled={submitting}
                required
              />
            </div>

            {/* PIN */}
            <div className="mb-3">
              <label
                htmlFor="transactionPin"
                className="form-label"
              >
                Transaction PIN
              </label>

              <input
                id="transactionPin"
                type="password"
                className="form-control"
                placeholder="Enter your transaction PIN"
                value={pin}
                onChange={(e) =>
                  setPin(e.target.value)
                }
                autoComplete="off"
                disabled={submitting}
                required
              />
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              className="btn btn-primary"
              disabled={
                submitting ||
                !account ||
                account.status !== "ACTIVE"
              }
            >
              {submitting
                ? "Processing..."
                : transactionType === "topup"
                  ? "Top Up"
                  : "Withdraw"}
            </button>
          </form>
        </div>
      </div>

      {/* Transaction History */}
      <div className="card shadow-sm">
        <div className="card-body">
          <h5>Transaction History</h5>

          <div className="table-responsive">
            <table className="table table-striped">
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Type</th>
                  <th>Amount</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>
                {transactions.map((tx) => (
                  <tr key={tx.id}>
                    <td>
                      {new Date(
                        tx.timestamp
                      ).toLocaleString()}
                    </td>

                    <td>{tx.type}</td>

                    <td>
                      ₹{Number(tx.amount).toFixed(2)}
                    </td>

                    <td>
                      <span
                        className={
                          tx.status === "SUCCESS"
                            ? "badge bg-success"
                            : "badge bg-danger"
                        }
                      >
                        {tx.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>

            {transactions.length === 0 && (
              <p className="text-muted">
                No transactions yet.
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
