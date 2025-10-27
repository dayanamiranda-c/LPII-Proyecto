package com.example.demo.service.impl;


import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Inventario;
import com.example.demo.entity.Inventario.InventarioId;
import com.example.demo.repository.InventarioRepository;
import com.example.demo.service.InventarioService;

@Service
public class InventarioServiceImpl implements InventarioService {

    @Autowired
    private InventarioRepository repo;

    @Override
    public List<Inventario> listar() {
        return repo.findAll();
    }

    @Override
    public Optional<Inventario> obtenerPorId(InventarioId id) {
        return repo.findById(id);
    }

    @Override
    public Inventario guardar(Inventario inventario) {
        return repo.save(inventario);
    }

    @Override
    public void eliminar(InventarioId id) {
        repo.deleteById(id);
    }
}
