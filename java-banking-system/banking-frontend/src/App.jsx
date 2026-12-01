import { useState } from "react";
import Login from "./pages/Login";
import { apiRequest } from "./services/api";
import CustomerDashboard from "./pages/CustomerDashboard";
import AdminDashboard from "./pages/AdminDashboard";

function App() {
  const [session, setSession] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleLogin(credentials) {
    setError("");
    setLoading(true);

    try {
      const user = await apiRequest(
        "/api/auth/me",
        credentials
      );

      if (!["ROLE_ADMIN", "ROLE_CUSTOMER"].includes(user.role)) {
        throw new Error("This account cannot use the dashboard");
      }

      setSession({ credentials, user });
    } catch (err) {
      if (err.message.includes("401")) {
        setError("Invalid username or password");
      } else {
        setError(err.message);
      }
    } finally {
      setLoading(false);
    }
  }

  if (!session) {
    return (
      <>
        <Login onLogin={handleLogin} />
        {loading && <p className="text-center">Signing in...</p>}
        {error && (
          <p className="text-danger text-center">{error}</p>
        )}
      </>
    );
  }

  return (
    <div className="container py-5">
      <div className="d-flex justify-content-between">
        <h2>Welcome, {session.user.username}</h2>
        <button
          className="btn btn-outline-danger"
          onClick={() => setSession(null)}
        >
          Logout
        </button>
      </div>

      <p>Role: {session.user.role}</p>

      {session.user.role === "ROLE_ADMIN" ? (
        <AdminDashboard credentials={session.credentials} />
      ) : (
        <CustomerDashboard credentials={session.credentials} />
      )}
    </div>
  );
}

export default App;
