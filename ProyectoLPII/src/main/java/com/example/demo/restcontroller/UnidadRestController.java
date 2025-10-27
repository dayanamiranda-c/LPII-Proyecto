package com.example.demo.restcontroller;

import com.example.demo.entity.Unidad;
import com.example.demo.service.UnidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/unidades")
public class UnidadRestController {

    @Autowired
    private UnidadService unidadService;

    @GetMapping
    public List<Unidad> listar() {
        return unidadService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Unidad> obtenerPorId(@PathVariable Integer id) {
        return unidadService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Unidad> crear(@RequestBody Unidad unidad) {
        if (unidad.getUnidadId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be null for creation");
        }
        // Consider setting ultimaActualizacion here if not handled by JPA/DB
        Unidad nuevaUnidad = unidadService.guardar(unidad);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaUnidad);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Unidad> actualizar(@PathVariable Integer id, @RequestBody Unidad unidad) {
         if (unidad.getUnidadId() != null && !unidad.getUnidadId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID in path must match ID in body");
         }
        if (!unidadService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        unidad.setUnidadId(id);
         // Consider setting ultimaActualizacion here if not handled by JPA/DB
        Unidad unidadActualizada = unidadService.guardar(unidad);
        return ResponseEntity.ok(unidadActualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!unidadService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        try {
             // Check if Unidad is used in ProductoUnidad before deleting
             // Add checks here if needed
            unidadService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
             // Log exception
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete unidad, it might be in use by products.");
        }
    }
}