// src/pages/Productos.jsx
import { useEffect, useState } from "react";
import { productosApi, movimientosApi } from "../services/api";

export default function Productos() {
  const [productos, setProductos] = useState([]);
  const [busqueda, setBusqueda]   = useState("");
  const [loading, setLoading]     = useState(true);
  const [modalStock, setModalStock] = useState(null); // producto seleccionado

  const cargar = async (nombre = "") => {
    setLoading(true);
    try {
      const params = nombre ? `nombre=${encodeURIComponent(nombre)}` : "";
      const data = await productosApi.listar(params);
      setProductos(data.content || []);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { cargar(); }, []);

  const handleBuscar = (e) => {
    e.preventDefault();
    cargar(busqueda);
  };

  const handleDesactivar = async (id) => {
    if (!confirm("¿Desactivar este producto?")) return;
    await productosApi.desactivar(id);
    cargar(busqueda);
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1>📋 Productos</h1>
      </div>

      {/* Buscador */}
      <form onSubmit={handleBuscar} className="search-form">
        <input
          type="text"
          placeholder="Buscar por nombre..."
          value={busqueda}
          onChange={(e) => setBusqueda(e.target.value)}
        />
        <button type="submit">Buscar</button>
      </form>

      {loading ? (
        <p>Cargando...</p>
      ) : (
        <table className="tabla">
          <thead>
            <tr>
              <th>Producto</th><th>SKU</th><th>Precio</th>
              <th>Stock</th><th>Categoría</th><th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {productos.map((p) => (
              <tr key={p.id}>
                <td>
                  {p.nombre}
                  {p.stockBajo && <span className="badge-alerta"> ⚠️ bajo</span>}
                </td>
                <td><code>{p.sku || "—"}</code></td>
                <td>${p.precio?.toFixed(2)}</td>
                <td style={{ color: p.stockBajo ? "#C0392B" : "inherit", fontWeight: "bold" }}>
                  {p.stock}
                </td>
                <td>{p.categoriaNombre || "—"}</td>
                <td className="acciones">
                  <button
                    className="btn-secondary"
                    onClick={() => setModalStock(p)}
                  >
                    Movimiento
                  </button>
                  <button
                    className="btn-danger"
                    onClick={() => handleDesactivar(p.id)}
                  >
                    Desactivar
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {/* Modal para registrar movimiento */}
      {modalStock && (
        <ModalMovimiento
          producto={modalStock}
          onClose={() => { setModalStock(null); cargar(busqueda); }}
        />
      )}
    </div>
  );
}

function ModalMovimiento({ producto, onClose }) {
  const [tipo, setTipo]       = useState("ENTRADA");
  const [cantidad, setCantidad] = useState(1);
  const [motivo, setMotivo]   = useState("");
  const [error, setError]     = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async () => {
    if (cantidad < 1) { setError("La cantidad debe ser al menos 1"); return; }
    setLoading(true);
    setError(null);
    try {
      await movimientosApi.registrar({
        productoId: producto.id,
        tipo,
        cantidad: Number(cantidad),
        motivo,
      });
      onClose();
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay">
      <div className="modal">
        <h2>Movimiento de Stock</h2>
        <p className="modal-sub">
          <strong>{producto.nombre}</strong> — Stock actual: <strong>{producto.stock}</strong>
        </p>

        <label>Tipo</label>
        <select value={tipo} onChange={(e) => setTipo(e.target.value)}>
          <option value="ENTRADA">ENTRADA (+)</option>
          <option value="SALIDA">SALIDA (–)</option>
          <option value="AJUSTE">AJUSTE</option>
        </select>

        <label>Cantidad</label>
        <input
          type="number" min="1"
          value={cantidad}
          onChange={(e) => setCantidad(e.target.value)}
        />

        <label>Motivo (opcional)</label>
        <input
          type="text" placeholder="ej. Compra proveedor, Venta..."
          value={motivo}
          onChange={(e) => setMotivo(e.target.value)}
        />

        {error && <p className="error">{error}</p>}

        <div className="modal-actions">
          <button onClick={onClose} className="btn-secondary" disabled={loading}>
            Cancelar
          </button>
          <button onClick={handleSubmit} className="btn-primary" disabled={loading}>
            {loading ? "Guardando..." : "Registrar"}
          </button>
        </div>
      </div>
    </div>
  );
}
