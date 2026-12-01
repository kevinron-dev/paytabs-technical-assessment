import { useEffect, useState } from "react";
import { apiRequest } from "../services/api";

export default function AdminDashboard({ credentials }) {
    const [transactions, setTransactions] = useState([]);
    const [cards, setCards] = useState([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(true);
    const [updatingCardId, setUpdatingCardId] = useState(null);

    async function loadCards() {
        try {
            const data = await apiRequest(
                "/api/admin/cards",
                credentials
            );

            setCards(data);
        } catch (err) {
            setError(err.message);
        }
    }

    async function changeCardStatus(cardId, action) {
        setUpdatingCardId(cardId);
        setError("");

        try {
            await apiRequest(
                `/api/admin/cards/${encodeURIComponent(cardId)}/${action}`,
                credentials,
                { method: "PUT" }
            );

            await loadCards();
        } catch (err) {
            setError(err.message);
        } finally {
            setUpdatingCardId(null);
        }
    }

    async function loadTransactions() {
        setLoading(true);

        try {
            const data = await apiRequest(
                "/api/transactions",
                credentials
            );

            setTransactions(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }

    async function refreshDashboard() {
        setError("");

        await Promise.all([
            loadCards(),
            loadTransactions()
        ]);
    }

    useEffect(() => {
        refreshDashboard();
    }, [credentials]);

    const successful = transactions.filter(
        tx => tx.status === "SUCCESS"
    ).length;

    const failed = transactions.filter(
        tx => tx.status === "FAILED"
    ).length;

    return (
        <div className="container py-4">

            <div className="d-flex justify-content-between align-items-center mb-4">
                <h3>Super Admin Dashboard</h3>

                <button
                    className="btn btn-outline-primary"
                    onClick={refreshDashboard}
                    disabled={loading}
                >
                    {loading ? "Refreshing..." : "Refresh"}
                </button>
            </div>

            {error && (
                <div className="alert alert-danger">
                    {error}
                </div>
            )}

            {/* Transaction Summary */}

            <div className="row g-3 mb-4">
                {[
                    ["Total Transactions", transactions.length],
                    ["Successful", successful],
                    ["Failed", failed]
                ].map(([label, value]) => (
                    <div className="col-md-4" key={label}>
                        <div className="card shadow-sm">
                            <div className="card-body">
                                <p className="text-muted">
                                    {label}
                                </p>
                                <h2>{value}</h2>
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            {/* Transaction History */}

            <div className="card shadow-sm">
                <div className="card-body">
                    <h5>All Transactions</h5>

                    {loading && (
                        <p>Loading transactions...</p>
                    )}

                    <div className="table-responsive">
                        <table className="table table-striped">
                            <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Card</th>
                                    <th>Type</th>
                                    <th>Amount</th>
                                    <th>Status</th>
                                    <th>Message</th>
                                </tr>
                            </thead>

                            <tbody>
                                {transactions.map(tx => (
                                    <tr key={tx.id}>
                                        <td>
                                            {tx.timestamp
                                                ? new Date(
                                                    tx.timestamp
                                                ).toLocaleString()
                                                : "N/A"}
                                        </td>

                                        <td>
                                            {tx.maskedCardNumber || "UNKNOWN"}
                                        </td>

                                        <td>
                                            {tx.type || "N/A"}
                                        </td>

                                        <td>
                                            {tx.amount != null
                                                ? `₹${Number(
                                                    tx.amount
                                                ).toFixed(2)}`
                                                : "N/A"}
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

                                        <td>
                                            {tx.message}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    {!loading && transactions.length === 0 && (
                        <p className="text-muted">
                            No transactions recorded yet.
                        </p>
                    )}
                </div>
            </div>

            {/* Card Management */}

            <div className="card shadow-sm mt-4">
                <div className="card-body">
                    <h5>Card Management</h5>

                    <div className="table-responsive">
                        <table className="table">
                            <thead>
                                <tr>
                                    <th>Card</th>
                                    <th>Card Holder</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>

                            <tbody>
                                {cards.map(card => (
                                    <tr key={card.cardId}>

                                        <td>
                                            {card.cardNumber}
                                        </td>

                                        <td>
                                            {card.cardHolder}
                                        </td>

                                        <td>
                                            <span
                                                className={
                                                    card.status === "ACTIVE"
                                                        ? "badge bg-success"
                                                        : "badge bg-danger"
                                                }
                                            >
                                                {card.status}
                                            </span>
                                        </td>

                                        <td>
                                            <button
                                                className={
                                                    card.status === "ACTIVE"
                                                        ? "btn btn-sm btn-danger"
                                                        : "btn btn-sm btn-success"
                                                }
                                                disabled={
                                                    updatingCardId === card.cardId
                                                }
                                                onClick={() =>
                                                    changeCardStatus(
                                                        card.cardId,
                                                        card.status === "ACTIVE"
                                                            ? "block"
                                                            : "unblock"
                                                    )
                                                }
                                            >
                                                {updatingCardId === card.cardId
                                                    ? "Updating..."
                                                    : card.status === "ACTIVE"
                                                        ? "Block"
                                                        : "Unblock"}
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    {cards.length === 0 && (
                        <p className="text-muted">
                            No cards found.
                        </p>
                    )}
                </div>
            </div>

        </div>
    );
}
