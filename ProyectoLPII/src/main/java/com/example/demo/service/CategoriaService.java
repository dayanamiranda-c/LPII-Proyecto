package com.example.demo.service;

import com.example.demo.entity.Categoria;
import java.util.List;
import java.util.Optional;

public interface CategoriaService {

    List<Categoria> listar();

    // ¡IMPORTANTE! Usar Short aquí para que el ServiceImpl lo implemente correctamente
    Optional<Categoria> obtenerPorId(Integer id); 

    Categoria guardar(Categoria categoria);

    // ¡IMPORTANTE! Usar Short aquí
    void eliminar(Integer id); 
}