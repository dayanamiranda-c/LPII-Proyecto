package com.example.demo.service.impl;

import com.example.demo.entity.Categoria;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime; // Necesario para la lógica de negocio
import java.util.List;
import java.util.Optional;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    @Autowired
    private CategoriaRepository repo;

    @Override
    public List<Categoria> listar() {
        return repo.findAll();
    }

    @Override
    // ¡CORRECCIÓN! El tipo de ID debe ser Short
    public Optional<Categoria> obtenerPorId(Integer id) { 
        return repo.findById(id);
    }

    @Override
    public Categoria guardar(Categoria categoria) {
        // Lógica de negocio esencial: actualizar el timestamp antes de guardar.
        categoria.setUltimaActualizacion(LocalDateTime.now());
        
        return repo.save(categoria);
    }

    @Override
    public void eliminar(Integer id) {
        repo.deleteById(id);
    }
}