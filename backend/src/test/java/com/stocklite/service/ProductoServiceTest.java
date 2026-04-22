package com.stocklite.service;

import com.stocklite.dto.*;
import com.stocklite.exception.RecursoNoEncontradoException;
import com.stocklite.exception.SkuDuplicadoException;
import com.stocklite.model.*;
import com.stocklite.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoService - Pruebas unitarias")
class ProductoServiceTest {

    @Mock private ProductoRepository    productoRepository;
    @Mock private CategoriaRepository   categoriaRepository;
    @Mock private MovimientoRepository  movimientoRepository;
    @InjectMocks private ProductoService productoService;

    private Usuario usuario;
    private Producto producto;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id(1L).nombre("Emilio").email("emilio@test.com")
                .rol(Usuario.Rol.ADMIN).build();

        categoria = Categoria.builder()
                .id(1L).nombre("Electrónica").build();

        producto = Producto.builder()
                .id(1L).nombre("Cable USB").sku("USB-001")
                .precio(new BigDecimal("50.00")).stock(10)
                .stockMinimo(3).activo(true).build();
    }

    // ── crear ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Crear producto sin stock inicial no genera movimiento")
    void crearProductoSinStockNoGeneraMovimiento() {
        var request = new CrearProductoRequest(
                "Nuevo producto", "NEW-001", null,
                new BigDecimal("100.00"), 0, 5, null);

        when(productoRepository.findBySku("NEW-001")).thenReturn(Optional.empty());
        when(productoRepository.save(any())).thenReturn(producto);

        productoService.crear(request, usuario);

        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Crear producto con stock inicial genera movimiento de ENTRADA")
    void crearProductoConStockGeneraMovimientoEntrada() {
        var request = new CrearProductoRequest(
                "Nuevo producto", "NEW-002", null,
                new BigDecimal("100.00"), 50, 5, null);

        var productoConStock = Producto.builder()
                .id(2L).nombre("Nuevo producto").stock(50).activo(true).build();

        when(productoRepository.findBySku("NEW-002")).thenReturn(Optional.empty());
        when(productoRepository.save(any())).thenReturn(productoConStock);
        when(movimientoRepository.save(any())).thenReturn(
                MovimientoStock.builder().id(1L).producto(productoConStock)
                        .tipo(TipoMovimiento.ENTRADA).cantidad(50)
                        .stockAnterior(0).stockResultante(50).build());

        productoService.crear(request, usuario);

        verify(movimientoRepository).save(any(MovimientoStock.class));
    }

    @Test
    @DisplayName("Lanzar excepción si SKU ya existe")
    void debeLanzarExcepcionSiSkuDuplicado() {
        var request = new CrearProductoRequest(
                "Duplicado", "USB-001", null,
                new BigDecimal("50.00"), 0, 5, null);

        when(productoRepository.findBySku("USB-001")).thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> productoService.crear(request, usuario))
                .isInstanceOf(SkuDuplicadoException.class)
                .hasMessageContaining("USB-001");

        verify(productoRepository, never()).save(any());
    }

    // ── movimientos de stock ──────────────────────────────────────────────────

    @Test
    @DisplayName("Registrar ENTRADA suma al stock")
    void registrarEntradaSumaAlStock() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(movimientoRepository.save(any())).thenAnswer(inv -> {
            MovimientoStock m = inv.getArgument(0);
            m.setId(10L);
            return m;
        });

        var request = new RegistrarMovimientoRequest(1L, TipoMovimiento.ENTRADA, 5, "Compra proveedor");
        productoService.registrarMovimientoStock(request, usuario);

        assertThat(producto.getStock()).isEqualTo(15); // 10 + 5
    }

    @Test
    @DisplayName("Registrar SALIDA resta del stock")
    void registrarSalidaRestaDelStock() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(movimientoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var request = new RegistrarMovimientoRequest(1L, TipoMovimiento.SALIDA, 3, "Venta");
        productoService.registrarMovimientoStock(request, usuario);

        assertThat(producto.getStock()).isEqualTo(7); // 10 - 3
    }

    @Test
    @DisplayName("Salida con stock insuficiente lanza excepción")
    void salidaConStockInsuficienteLanzaExcepcion() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        var request = new RegistrarMovimientoRequest(1L, TipoMovimiento.SALIDA, 99, "Error");

        assertThatThrownBy(() -> productoService.registrarMovimientoStock(request, usuario))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Stock insuficiente");

        // El stock no debe haber cambiado
        assertThat(producto.getStock()).isEqualTo(10);
    }

    // ── alertas ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("alertasStockBajo retorna productos con stock <= stockMinimo")
    void debeRetornarProductosConStockBajo() {
        var productoStockBajo = Producto.builder()
                .id(2L).nombre("Producto crítico")
                .stock(2).stockMinimo(5).activo(true).build();

        when(productoRepository.findConStockBajo()).thenReturn(List.of(productoStockBajo));

        var alertas = productoService.alertasStockBajo();

        assertThat(alertas).hasSize(1);
        assertThat(alertas.get(0).stockBajo()).isTrue();
    }

    @Test
    @DisplayName("Buscar producto por id retorna DTO correcto")
    void debeBuscarProductoPorId() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        var response = productoService.buscarPorId(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.sku()).isEqualTo("USB-001");
        assertThat(response.stock()).isEqualTo(10);
    }

    @Test
    @DisplayName("Buscar producto inexistente lanza excepción")
    void debeLanzarExcepcionProductoNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.buscarPorId(99L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
