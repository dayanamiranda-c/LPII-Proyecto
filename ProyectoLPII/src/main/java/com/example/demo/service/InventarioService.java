package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import com.example.demo.entity.Inventario;
import com.example.demo.entity.Inventario.InventarioId;

public interface InventarioService {
    List<Inventario> listar();
    Optional<Inventario> obtenerPorId(InventarioId id);
    Inventario guardar(Inventario inventario);
    void eliminar(InventarioId id);
	
}
