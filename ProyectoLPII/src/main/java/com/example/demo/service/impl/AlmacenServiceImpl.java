package com.example.demo.service.impl;



import com.example.demo.entity.Almacen;
import com.example.demo.repository.AlmacenRepository;
import com.example.demo.service.AlmacenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AlmacenServiceImpl implements AlmacenService {

    @Autowired
    private AlmacenRepository repo;

    @Override
    public List<Almacen> listar() {
        return repo.findAll();
    }

    @Override
    public Optional<Almacen> obtenerPorId(Integer id) {
        return repo.findById(id);
    }

    @Override
    public Almacen guardar(Almacen almacen) {
        return repo.save(almacen);
    }

    @Override
    public void eliminar(Integer id) {
        repo.deleteById(id);
    }
}
