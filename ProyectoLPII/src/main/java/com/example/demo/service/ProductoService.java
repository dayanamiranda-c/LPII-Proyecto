package com.example.demo.service;



import com.example.demo.entity.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> listar();
    Optional<Producto> obtenerPorId(Integer id);
    Producto guardar(Producto producto);
    void eliminar(Integer id);
}
