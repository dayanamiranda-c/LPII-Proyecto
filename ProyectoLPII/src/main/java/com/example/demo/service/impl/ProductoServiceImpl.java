package com.example.demo.service.impl;



import com.example.demo.entity.Producto;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository repo;

    @Override
    public List<Producto> listar() {
        return repo.findAll();
    }

    @Override
    public Optional<Producto> obtenerPorId(Integer id) {
        return repo.findById(id);
    }

    @Override
    public Producto guardar(Producto producto) {
        return repo.save(producto);
    }

    @Override
    public void eliminar(Integer id) {
        repo.deleteById(id);
    }
}
