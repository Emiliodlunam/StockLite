package com.stocklite.service;

import com.stocklite.dto.*;
import com.stocklite.exception.*;
import com.stocklite.model.*;
import com.stocklite.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MovimientoRepository movimientoRepository;

    @Transactional
    public ProductoResponse crear(CrearProductoRequest request, Usuario usuario) {
        if (request.sku() != null && productoRepository.findBySku(request.sku()).isPresent()) {
            throw new SkuDuplicadoException(request.sku());
        }

        Categoria categoria = null;
        if (request.categoriaId() != null) {
            categoria = categoriaRepository.findById(request.categoriaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", request.categoriaId()));
        }

        int stockInicial = request.stockInicial() != null ? request.stockInicial() : 0;

        var producto = Producto.builder()
                .nombre(request.nombre())
                .sku(request.sku())
                .descripcion(request.descripcion())
                .precio(request.precio())
                .stock(stockInicial)
                .stockMinimo(request.stockMinimo() != null ? request.stockMinimo() : 5)
                .categoria(categoria)
                .build();

        var guardado = productoRepository.save(producto);

        // Registrar movimiento inicial si hay stock
        if (stockInicial > 0) {
            registrarMovimiento(guardado, TipoMovimiento.ENTRADA, stockInicial,
                    "Stock inicial al crear producto", usuario, 0);
        }

        return ProductoResponse.from(guardado);
    }

    @Transactional(readOnly = true)
    public Page<ProductoResponse> listar(Long categoriaId, String nombre, Pageable pageable) {
        if (nombre != null && !nombre.isBlank()) {
            return productoRepository.buscarPorNombre(nombre, pageable).map(ProductoResponse::from);
        }
        if (categoriaId != null) {
            return productoRepository.findByCategoriaIdAndActivoTrue(categoriaId, pageable)
                    .map(ProductoResponse::from);
        }
        return productoRepository.findByActivoTrue(pageable).map(ProductoResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductoResponse buscarPorId(Long id) {
        return ProductoResponse.from(obtener(id));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ActualizarProductoRequest request) {
        var producto = obtener(id);

        if (request.nombre() != null)      producto.setNombre(request.nombre());
        if (request.descripcion() != null) producto.setDescripcion(request.descripcion());
        if (request.precio() != null)      producto.setPrecio(request.precio());
        if (request.stockMinimo() != null) producto.setStockMinimo(request.stockMinimo());

        if (request.categoriaId() != null) {
            var cat = categoriaRepository.findById(request.categoriaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", request.categoriaId()));
            producto.setCategoria(cat);
        }

        return ProductoResponse.from(producto);
    }

    @Transactional
    public MovimientoResponse registrarMovimientoStock(
            RegistrarMovimientoRequest request, Usuario usuario) {

        // @Version aquí previene que dos hilos modifiquen el stock al mismo tiempo
        var producto = obtener(request.productoId());
        int stockAnterior = producto.getStock();

        int delta = request.tipo() == TipoMovimiento.SALIDA
                ? -request.cantidad()
                : request.cantidad();

        producto.ajustarStock(delta); // lanza excepción si stock insuficiente

        return registrarMovimiento(
                producto, request.tipo(), request.cantidad(),
                request.motivo(), usuario, stockAnterior);
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> alertasStockBajo() {
        return productoRepository.findConStockBajo()
                .stream().map(ProductoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Page<MovimientoResponse> historialMovimientos(Long productoId, Pageable pageable) {
        return movimientoRepository
                .findByProductoIdOrderByCreatedAtDesc(productoId, pageable)
                .map(MovimientoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<MovimientoResponse> todosLosMovimientos(Pageable pageable) {
        return movimientoRepository.findAllOrderByCreatedAtDesc(pageable)
                .map(MovimientoResponse::from);
    }

    @Transactional
    public void desactivar(Long id) {
        obtener(id).setActivo(false);
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        long total     = productoRepository.count();
        long stockBajo = productoRepository.findConStockBajo().size();
        long cats      = categoriaRepository.count();
        return new DashboardResponse(total, stockBajo, cats, 0);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Producto obtener(Long id) {
        return productoRepository.findById(id)
                .filter(Producto::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }

    private MovimientoResponse registrarMovimiento(Producto producto, TipoMovimiento tipo,
                                                    int cantidad, String motivo,
                                                    Usuario usuario, int stockAnterior) {
        var mov = MovimientoStock.builder()
                .producto(producto)
                .tipo(tipo)
                .cantidad(cantidad)
                .stockAnterior(stockAnterior)
                .stockResultante(producto.getStock())
                .motivo(motivo)
                .usuario(usuario)
                .build();
        return MovimientoResponse.from(movimientoRepository.save(mov));
    }
}
