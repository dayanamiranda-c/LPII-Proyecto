package com.example.demo.service.impl;

import com.example.demo.entity.InventarioMovimiento;
import com.example.demo.repository.InventarioMovimientoRepository;
import com.example.demo.service.InventarioMovimientoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InventarioMovimientoServiceImpl implements InventarioMovimientoService {

    @Autowired
    private InventarioMovimientoRepository movimientoRepository;

    // Optional: Inject InventarioService to update stock when saving movements
    // @Autowired
    // private InventarioService inventarioService;

    @Override
    public List<InventarioMovimiento> listarTodos() {
        return movimientoRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaMovimiento"));
    }

    @Override
    public Optional<InventarioMovimiento> obtenerPorId(Long id) {
        return movimientoRepository.findById(id);
    }

    @Override
    @Transactional
    public InventarioMovimiento guardar(InventarioMovimiento movimiento) {
        if (movimiento.getFechaMovimiento() == null) {
            movimiento.setFechaMovimiento(LocalDateTime.now());
        }
        if (movimiento.getAlmacen() == null || movimiento.getAlmacen().getAlmacenId() == null) {
            throw new IllegalArgumentException("Almacen ID cannot be null");
        }
        if (movimiento.getProducto() == null || movimiento.getProducto().getProductoId() == null) {
             throw new IllegalArgumentException("Producto ID cannot be null");
        }
        if (movimiento.getCantidad() == null || movimiento.getCantidad().signum() == 0) {
             throw new IllegalArgumentException("Quantity cannot be null or zero");
        }
        if (movimiento.getTipoMovimiento() == null) {
             throw new IllegalArgumentException("Movement type cannot be null");
        }


        // --- !!! CRITICAL: Stock Update Logic !!! ---
        // This is a simplified example. You need robust error handling
        // and potentially locking depending on concurrency needs.
        /*
        Integer almacenId = movimiento.getAlmacen().getAlmacenId();
        Integer productoId = movimiento.getProducto().getProductoId();
        BigDecimal changeQuantity = movimiento.getCantidad();

        if (movimiento.getTipoMovimiento() == InventarioMovimiento.TipoMovimiento.SALIDA) {
            changeQuantity = changeQuantity.negate(); // Make quantity negative for subtraction
        } else if (movimiento.getTipoMovimiento() == InventarioMovimiento.TipoMovimiento.AJUSTE) {
             // For AJUSTE, the provided quantity IS the new quantity, calculate difference
             Inventario currentStock = inventarioService.obtenerPorId(new Inventario.InventarioId(almacenId, productoId))
                                        .orElse(null); // Handle case where stock record doesn't exist?
             if (currentStock != null) {
                 changeQuantity = movimiento.getCantidad().subtract(currentStock.getCantidad());
             } else {
                 // If adjusting non-existent stock, treat it like an ENTRADA? Or throw error?
                 // For simplicity here, treat as ENTRADA if no prior stock
                 // changeQuantity = movimiento.getCantidad();
                 throw new RuntimeException("Cannot adjust stock for non-existent inventory record.");
             }
        }


        // Update the stock in Inventario table
        inventarioService.actualizarStock(almacenId, productoId, changeQuantity); // Need this method in InventarioService
        */

        // Save the movement record itself
        return movimientoRepository.save(movimiento);
    }

}