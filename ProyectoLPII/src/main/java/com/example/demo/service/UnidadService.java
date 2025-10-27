package com.example.demo.service;

import com.example.demo.entity.Unidad;
import java.util.List;
import java.util.Optional;

public interface UnidadService {

    List<Unidad> listar();

    Optional<Unidad> obtenerPorId(Integer id); 

    Unidad guardar(Unidad unidad);

    void eliminar(Integer id); 
}