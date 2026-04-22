// src/App.jsx
import { useState } from "react";
import { AuthProvider, useAuth } from "./context/AuthContext";
import Dashboard from "./pages/Dashboard";
import Productos from "./pages/Productos";
import { authApi } from "./services/api";
import "./App.css";

function Login() {
  const { login } = useAuth();
  const [email, setEmail]       = useState("");
  const [pass, setPass]         = useState("");
  const [error, setError]       = useState(null);
  const [loading, setLoading]   = useState(false);

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const data = await authApi.login(email, pass);
      login(data.token);
    } catch (err) {
      setError("Credenciales inválidas");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <h1>📦 StockLite</h1>
        <p className="login-sub">Mini ERP de Inventario</p>
        <form onSubmit={handleLogin}>
          <input
            type="email" placeholder="Email"
            value={email} onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            type="password" placeholder="Contraseña"
            value={pass} onChange={(e) => setPass(e.target.value)}
            required
          />
          {error && <p className="error">{error}</p>}
          <button type="submit" disabled={loading}>
            {loading ? "Entrando..." : "Iniciar sesión"}
          </button>
        </form>
      </div>
    </div>
  );
}

function AppContent() {
  const { isAuth, usuario, logout } = useAuth();
  const [pagina, setPagina] = useState("dashboard");

  if (!isAuth) return <Login />;

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="sidebar-logo">📦 StockLite</div>
        <nav>
          <button
            className={pagina === "dashboard" ? "nav-active" : ""}
            onClick={() => setPagina("dashboard")}
          >
            🏠 Dashboard
          </button>
          <button
            className={pagina === "productos" ? "nav-active" : ""}
            onClick={() => setPagina("productos")}
          >
            📋 Productos
          </button>
        </nav>
        <div className="sidebar-footer">
          <span>{usuario?.nombre}</span>
          <button onClick={logout} className="btn-logout">Salir</button>
        </div>
      </aside>

      <main className="main-content">
        {pagina === "dashboard" && <Dashboard />}
        {pagina === "productos" && <Productos />}
      </main>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}
