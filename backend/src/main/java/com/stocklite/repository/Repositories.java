package com.stocklite.repository;

import com.stocklite.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    boolean existsByNombre(String nombre);
}

interface ProductoRepository extends JpaRepository<Producto, Long> {

    Page<Producto> findByActivoTrue(Pageable pageable);

    Page<Producto> findByCategoriaIdAndActivoTrue(Long categoriaId, Pageable pageable);

    Optional<Producto> findBySku(String sku);

    // Productos con stock bajo (para alertas)
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.stock <= p.stockMinimo ORDER BY p.stock ASC")
    List<Producto> findConStockBajo();

    @Query("SELECT p FROM Producto p WHERE p.activo = true AND " +
           "(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) " +
           "ORDER BY p.nombre ASC")
    Page<Producto> buscarPorNombre(@Param("nombre") String nombre, Pageable pageable);
}

interface MovimientoRepository extends JpaRepository<MovimientoStock, Long> {
    Page<MovimientoStock> findByProductoIdOrderByCreatedAtDesc(Long productoId, Pageable pageable);

    @Query("SELECT m FROM MovimientoStock m ORDER BY m.createdAt DESC")
    Page<MovimientoStock> findAllOrderByCreatedAtDesc(Pageable pageable);
}

interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
}
