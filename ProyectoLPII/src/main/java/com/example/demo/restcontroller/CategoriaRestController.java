package com.example.demo.restcontroller;

import com.example.demo.entity.Categoria;
import com.example.demo.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias") // Base path for API
public class CategoriaRestController {

    @Autowired
    private CategoriaService categoriaService;

    // GET all
    @GetMapping
    public List<Categoria> listar() {
        return categoriaService.listar();
    }

    // GET by ID
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> obtenerPorId(@PathVariable Integer id) {
        // Use the Optional returning method from service for better handling
        return categoriaService.obtenerPorId(id)
                .map(ResponseEntity::ok) // If found, return 200 OK with categoria
                .orElse(ResponseEntity.notFound().build()); // If not found, return 404 Not Found
    }

    // POST - Create
    @PostMapping
    public ResponseEntity<Categoria> crear(@RequestBody Categoria categoria) {
        // Ensure ID is null for creation
        if (categoria.getCategoriaId() != null) {
            // Or throw a custom exception
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be null for creation");
        }
        Categoria nuevaCategoria = categoriaService.guardar(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    // PUT - Update
    @PutMapping("/{id}")
    public ResponseEntity<Categoria> actualizar(@PathVariable Integer id, @RequestBody Categoria categoria) {
        // Check if the ID in path matches ID in body (optional but good practice)
         if (categoria.getCategoriaId() != null && !categoria.getCategoriaId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID in path must match ID in body");
         }

        // Check if category exists
        if (!categoriaService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        categoria.setCategoriaId(id); // Ensure ID is set for update
        Categoria categoriaActualizada = categoriaService.guardar(categoria);
        return ResponseEntity.ok(categoriaActualizada);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!categoriaService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        try {
            categoriaService.eliminar(id);
            return ResponseEntity.noContent().build(); // Return 204 No Content on success
        } catch (Exception e) {
             // Handle potential database constraints (e.g., category in use by products)
             // Log the exception: log.error("Error deleting category {}", id, e);
             throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete category, it might be in use.");
        }
    }
}