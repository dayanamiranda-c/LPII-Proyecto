package com.example.demo.service;

import com.example.demo.entity.InventarioMovimiento;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing inventory movements (InventarioMovimiento).
 */
public interface InventarioMovimientoService {

    List<InventarioMovimiento> listarTodos();

    Optional<InventarioMovimiento> obtenerPorId(Long id);

    InventarioMovimiento guardar(InventarioMovimiento movimiento);

    // You might add more specific methods later, e.g.:
    // List<InventarioMovimiento> buscarPorProductoId(Integer productoId);
    // List<InventarioMovimiento> buscarPorAlmacenId(Integer almacenId);
    // List<InventarioMovimiento> buscarPorRangoFechas(LocalDateTime inicio, LocalDateTime fin);

}