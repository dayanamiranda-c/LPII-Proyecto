package com.example.demo.restcontroller;

import com.example.demo.entity.Almacen;
import com.example.demo.service.AlmacenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/almacenes")
public class AlmacenRestController {

    @Autowired
    private AlmacenService almacenService;

    @GetMapping
    public List<Almacen> listar() {
        return almacenService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Almacen> obtenerPorId(@PathVariable Integer id) {
        return almacenService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Almacen> crear(@RequestBody Almacen almacen) {
        if (almacen.getAlmacenId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be null for creation");
        }
        // Consider setting ultimaActualizacion here if not handled by JPA/DB
        Almacen nuevoAlmacen = almacenService.guardar(almacen);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoAlmacen);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Almacen> actualizar(@PathVariable Integer id, @RequestBody Almacen almacen) {
         if (almacen.getAlmacenId() != null && !almacen.getAlmacenId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID in path must match ID in body");
         }
        if (!almacenService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        almacen.setAlmacenId(id);
        // Consider setting ultimaActualizacion here if not handled by JPA/DB
        Almacen almacenActualizado = almacenService.guardar(almacen);
        return ResponseEntity.ok(almacenActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!almacenService.obtenerPorId(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        try {
            almacenService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            // Log exception
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete almacen, it might be in use.");
        }
    }
}