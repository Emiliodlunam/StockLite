package com.stocklite.dto;

import com.stocklite.model.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// ── Producto ─────────────────────────────────────────────────────────────────

public record CrearProductoRequest(
        @NotBlank String nombre,
        String sku,
        String descripcion,
        @NotNull @DecimalMin("0.00") BigDecimal precio,
        @Min(0) Integer stockInicial,
        @Min(0) Integer stockMinimo,
        Long categoriaId
) {}

public record ActualizarProductoRequest(
        String nombre,
        String descripcion,
        @DecimalMin("0.00") BigDecimal precio,
        @Min(0) Integer stockMinimo,
        Long categoriaId
) {}

public record ProductoResponse(
        Long id, String nombre, String sku, String descripcion,
        BigDecimal precio, Integer stock, Integer stockMinimo,
        boolean stockBajo, String categoriaNombre, Boolean activo
) {
    public static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(), p.getNombre(), p.getSku(), p.getDescripcion(),
                p.getPrecio(), p.getStock(), p.getStockMinimo(),
                p.stockBajo(),
                p.getCategoria() != null ? p.getCategoria().getNombre() : null,
                p.getActivo()
        );
    }
}

// ── Movimiento ───────────────────────────────────────────────────────────────

public record RegistrarMovimientoRequest(
        @NotNull Long productoId,
        @NotNull TipoMovimiento tipo,
        @NotNull @Min(1) Integer cantidad,
        String motivo
) {}

public record MovimientoResponse(
        Long id, String productoNombre, String productoSku,
        TipoMovimiento tipo, Integer cantidad,
        Integer stockAnterior, Integer stockResultante,
        String motivo, String usuarioNombre, LocalDateTime fecha
) {
    public static MovimientoResponse from(MovimientoStock m) {
        return new MovimientoResponse(
                m.getId(),
                m.getProducto().getNombre(),
                m.getProducto().getSku(),
                m.getTipo(),
                m.getCantidad(),
                m.getStockAnterior(),
                m.getStockResultante(),
                m.getMotivo(),
                m.getUsuario() != null ? m.getUsuario().getNombre() : "Sistema",
                m.getCreatedAt()
        );
    }
}

// ── Dashboard ────────────────────────────────────────────────────────────────

public record DashboardResponse(
        long totalProductos,
        long productosStockBajo,
        long totalCategorias,
        long movimientosHoy
) {}

// ── Auth ─────────────────────────────────────────────────────────────────────

public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String contrasena
) {}

public record TokenResponse(String token, String nombre, String email, String rol) {}
