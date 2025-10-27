package com.example.demo.service;


import com.example.demo.entity.Almacen;
import java.util.List;
import java.util.Optional;

public interface AlmacenService {
    List<Almacen> listar();
    Optional<Almacen> obtenerPorId(Integer id);
    Almacen guardar(Almacen almacen);
    void eliminar(Integer id);
}
