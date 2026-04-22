package com.stocklite.controller;

import com.stocklite.dto.*;
import com.stocklite.model.Usuario;
import com.stocklite.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Productos", description = "Gestión de inventario")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    @Operation(summary = "Listar productos (filtros: categoriaId, nombre)")
    public ResponseEntity<Page<ProductoResponse>> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String nombre,
            @PageableDefault(size = 20, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(productoService.listar(categoriaId, nombre, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear producto con stock inicial")
    public ResponseEntity<ProductoResponse> crear(
            @RequestBody @Valid CrearProductoRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.crear(request, usuario));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos del producto (no modifica stock directamente)")
    public ResponseEntity<ProductoResponse> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid ActualizarProductoRequest request) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar producto (soft delete)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        productoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/alertas/stock-bajo")
    @Operation(summary = "Productos con stock igual o por debajo del mínimo")
    public ResponseEntity<List<ProductoResponse>> alertasStockBajo() {
        return ResponseEntity.ok(productoService.alertasStockBajo());
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Métricas generales del inventario")
    public ResponseEntity<DashboardResponse> dashboard() {
        return ResponseEntity.ok(productoService.dashboard());
    }
}

@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer-jwt")
@Tag(name = "Movimientos", description = "Entradas, salidas y ajustes de stock")
class MovimientoController {

    private final ProductoService productoService;

    @PostMapping
    @Operation(summary = "Registrar entrada, salida o ajuste de stock",
               description = "ENTRADA suma al stock, SALIDA resta, AJUSTE establece el delta indicado.")
    public ResponseEntity<MovimientoResponse> registrar(
            @RequestBody @Valid RegistrarMovimientoRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.registrarMovimientoStock(request, usuario));
    }

    @GetMapping("/producto/{productoId}")
    @Operation(summary = "Historial de movimientos de un producto")
    public ResponseEntity<Page<MovimientoResponse>> porProducto(
            @PathVariable Long productoId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(productoService.historialMovimientos(productoId, pageable));
    }

    @GetMapping
    @Operation(summary = "Todos los movimientos (paginado, más reciente primero)")
    public ResponseEntity<Page<MovimientoResponse>> todos(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(productoService.todosLosMovimientos(pageable));
    }
}
