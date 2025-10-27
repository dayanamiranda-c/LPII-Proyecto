package com.example.demo.restcontroller;

import com.example.demo.entity.Producto;
import com.example.demo.service.ProductoService;
import com.example.demo.service.CategoriaService; // Needed for validation/lookup if needed
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoRestController {

    @Autowired
    private ProductoService productoService;

    // Optional: Inject CategoriaService if you need to validate Categoria ID on create/update
    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public List<Producto> listar() {
        return productoService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Integer id) {
        return productoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Producto> crear(@RequestBody Producto producto) {
        if (producto.getProductoId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be null for creation");
        }
        // Optional: Validate if Categoria exists
        if (producto.getCategoria() == null || producto.getCategoria().getCategoriaId() == null ||
            !categoriaService.obtenerPorId(producto.getCategoria().getCategoriaId()).isPresent()) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid Categoria ID is required");
        }
        // Consider setting creadoEn/ultimaActualizacion if not handled by JPA/DB

        Producto nuevoProducto = productoService.guardar(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Integer id, @RequestBody Producto producto) {
         if (producto.getProductoId() != null && !producto.getProductoId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID in path must match ID in body");
         }
        Optional<Producto> existenteOpt = productoService.obtenerPorId(id);
        if (!existenteOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        // Optional: Validate if Categoria exists
         if (producto.getCategoria() == null || producto.getCategoria().getCategoriaId() == null ||
             !categoriaService.obtenerPorId(producto.getCategoria().getCategoriaId()).isPresent()) {
              throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid Categoria ID is required");
         }

        producto.setProductoId(id);
        // Keep original creadoEn date if desired
        producto.setCreadoEn(existenteOpt.get().getCreadoEn());
        // Consider setting ultimaActualizacion if not handled by JPA/DB

        Producto productoActualizado = productoService.guardar(producto);
        return ResponseEntity.ok(productoActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!productoService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        try {
            // Check related entities (Inventario, ProductoUnidad, InventarioMovimiento) before deleting
            // Add checks here if needed, based on your service layer capabilities
            productoService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
             // Log exception
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete producto, it might be in use in inventory or units.");
        }
    }
}