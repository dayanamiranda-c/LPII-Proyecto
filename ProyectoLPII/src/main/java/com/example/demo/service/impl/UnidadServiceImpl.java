package com.example.demo.service.impl;

import com.example.demo.entity.Unidad;
import com.example.demo.repository.UnidadRepository;
import com.example.demo.service.UnidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UnidadServiceImpl implements UnidadService {

    @Autowired
    private UnidadRepository repo;

    @Override
    public List<Unidad> listar() {
        return repo.findAll();
    }

    @Override
    public Optional<Unidad> obtenerPorId(Integer id) { 
        return repo.findById(id);
    }

    @Override
    public Unidad guardar(Unidad unidad) {
        // Lógica de negocio: actualizar el timestamp antes de guardar.
        unidad.setUltimaActualizacion(LocalDateTime.now());
        return repo.save(unidad);
    }

    @Override
    public void eliminar(Integer id) {
        repo.deleteById(id);
    }
}