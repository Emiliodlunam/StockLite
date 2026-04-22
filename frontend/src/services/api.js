// src/services/api.js
const BASE = "http://localhost:8083/api";

function getToken() {
  return localStorage.getItem("token");
}

async function request(method, path, body = null) {
  const headers = { "Content-Type": "application/json" };
  const token = getToken();
  if (token) headers["Authorization"] = `Bearer ${token}`;

  const res = await fetch(`${BASE}${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.detail || `Error ${res.status}`);
  }

  if (res.status === 204) return null;
  return res.json();
}

// ── Auth ──────────────────────────────────────────────────────────────────────
export const authApi = {
  login: (email, contrasena) =>
    request("POST", "/auth/login", { email, contrasena }),
};

// ── Productos ─────────────────────────────────────────────────────────────────
export const productosApi = {
  listar:   (params = "") => request("GET", `/productos?${params}`),
  buscar:   (id)          => request("GET", `/productos/${id}`),
  crear:    (data)        => request("POST", "/productos", data),
  actualizar: (id, data)  => request("PUT", `/productos/${id}`, data),
  desactivar: (id)        => request("DELETE", `/productos/${id}`),
  alertas:  ()            => request("GET", "/productos/alertas/stock-bajo"),
  dashboard: ()           => request("GET", "/productos/dashboard"),
};

// ── Movimientos ───────────────────────────────────────────────────────────────
export const movimientosApi = {
  registrar:    (data) => request("POST", "/movimientos", data),
  porProducto:  (id, page = 0) =>
    request("GET", `/movimientos/producto/${id}?page=${page}&size=10`),
  todos:        (page = 0) =>
    request("GET", `/movimientos?page=${page}&size=20`),
};
