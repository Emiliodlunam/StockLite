// src/pages/Dashboard.jsx
import { useEffect, useState } from "react";
import { productosApi } from "../services/api";

export default function Dashboard() {
  const [stats, setStats]       = useState(null);
  const [alertas, setAlertas]   = useState([]);
  const [loading, setLoading]   = useState(true);
  const [error, setError]       = useState(null);

  useEffect(() => {
    async function cargar() {
      try {
        const [dashboard, stockBajo] = await Promise.all([
          productosApi.dashboard(),
          productosApi.alertas(),
        ]);
        setStats(dashboard);
        setAlertas(stockBajo);
      } catch (e) {
        setError(e.message);
      } finally {
        setLoading(false);
      }
    }
    cargar();
  }, []);

  if (loading) return <div className="loading">Cargando...</div>;
  if (error)   return <div className="error">Error: {error}</div>;

  return (
    <div className="dashboard">
      <h1>📦 Dashboard StockLite</h1>

      {/* Tarjetas de métricas */}
      <div className="cards">
        <MetricaCard titulo="Total Productos"  valor={stats.totalProductos}   color="#1E6B3C" />
        <MetricaCard titulo="Stock Bajo"       valor={stats.productosStockBajo} color="#E07B00" />
        <MetricaCard titulo="Categorías"       valor={stats.totalCategorias}  color="#1A5276" />
      </div>

      {/* Alertas de stock bajo */}
      {alertas.length > 0 && (
        <section className="alertas">
          <h2>⚠️ Productos con stock bajo</h2>
          <table>
            <thead>
              <tr>
                <th>Producto</th><th>SKU</th>
                <th>Stock actual</th><th>Mínimo</th>
              </tr>
            </thead>
            <tbody>
              {alertas.map((p) => (
                <tr key={p.id} className="alerta-fila">
                  <td>{p.nombre}</td>
                  <td><code>{p.sku}</code></td>
                  <td style={{ color: "#C0392B", fontWeight: "bold" }}>{p.stock}</td>
                  <td>{p.stockMinimo}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </div>
  );
}

function MetricaCard({ titulo, valor, color }) {
  return (
    <div className="metrica-card" style={{ borderTop: `4px solid ${color}` }}>
      <span className="metrica-valor" style={{ color }}>{valor}</span>
      <span className="metrica-titulo">{titulo}</span>
    </div>
  );
}
