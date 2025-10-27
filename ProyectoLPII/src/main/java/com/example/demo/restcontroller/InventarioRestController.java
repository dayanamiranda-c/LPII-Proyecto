package com.example.demo.restcontroller;

import com.example.demo.entity.Inventario;
import com.example.demo.entity.Inventario.InventarioId;
import com.example.demo.service.InventarioService;
// Import services if needed for validation (e.g., AlmacenService, ProductoService)
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/inventario")
public class InventarioRestController {

    @Autowired
    private InventarioService inventarioService;

    // Optional: Inject services for validation
    // @Autowired private AlmacenService almacenService;
    // @Autowired private ProductoService productoService;

    @GetMapping
    public List<Inventario> listar() {
        return inventarioService.listar();
    }

    // GET by composite ID
    @GetMapping("/almacen/{almacenId}/producto/{productoId}")
    public ResponseEntity<Inventario> obtenerPorId(@PathVariable Integer almacenId, @PathVariable Integer productoId) {
        InventarioId id = new InventarioId(almacenId, productoId);
        return inventarioService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST - Create (Usually inventory records are created implicitly via movements,
    // but providing a POST might be needed for initial setup)
    @PostMapping
    public ResponseEntity<Inventario> crear(@RequestBody Inventario inventario) {
        // ID must be fully populated for creation here, as it's composite
        if (inventario.getId() == null || inventario.getId().getAlmacenId() == null || inventario.getId().getProductoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Composite ID (almacenId, productoId) must be provided in the 'id' field for creation");
        }
        // Check if record already exists
        if (inventarioService.obtenerPorId(inventario.getId()).isPresent()) {
             throw new ResponseStatusException(HttpStatus.CONFLICT, "Inventory record already exists for this almacen and producto.");
        }
        // Optional: Validate if Almacen and Producto exist
        // if (!almacenService.obtenerPorId(inventario.getId().getAlmacenId()).isPresent()) ...
        // if (!productoService.obtenerPorId(inventario.getId().getProductoId()).isPresent()) ...

        Inventario nuevoInventario = inventarioService.guardar(inventario);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoInventario);
    }

    // PUT - Update (Typically only quantity/min/max are updated)
    @PutMapping("/almacen/{almacenId}/producto/{productoId}")
    public ResponseEntity<Inventario> actualizar(@PathVariable Integer almacenId, @PathVariable Integer productoId, @RequestBody Inventario inventarioRequest) {
        InventarioId id = new InventarioId(almacenId, productoId);

        // Check consistency (optional)
        if (inventarioRequest.getId() != null && !id.equals(inventarioRequest.getId())) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID in path must match ID in body");
        }

        Optional<Inventario> existenteOpt = inventarioService.obtenerPorId(id);
        if (!existenteOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Inventario inventarioExistente = existenteOpt.get();
        // Update only relevant fields (quantity, stockMin, stockMax)
        inventarioExistente.setCantidad(inventarioRequest.getCantidad());
        inventarioExistente.setStockMin(inventarioRequest.getStockMin());
        inventarioExistente.setStockMax(inventarioRequest.getStockMax());
        // Do NOT overwrite the ID from the request body, use the one from path/existing
        inventarioExistente.setId(id);
         // Consider setting ultimaActualizacion if not handled by JPA/DB

        Inventario inventarioActualizado = inventarioService.guardar(inventarioExistente);
        return ResponseEntity.ok(inventarioActualizado);
    }

    // DELETE - (Deleting inventory records might not be standard practice;
    // usually quantity becomes 0. Provided for completeness.)
    @DeleteMapping("/almacen/{almacenId}/producto/{productoId}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer almacenId, @PathVariable Integer productoId) {
        InventarioId id = new InventarioId(almacenId, productoId);
        if (!inventarioService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        try {
            // Consider checking movements before deleting
            inventarioService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            // Log exception
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error deleting inventory record.");
        }
    }
}