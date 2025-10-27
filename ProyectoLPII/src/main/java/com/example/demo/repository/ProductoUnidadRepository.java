package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.ProductoUnidad;
import com.example.demo.entity.ProductoUnidad.ProductoUnidadId;

@Repository
public interface ProductoUnidadRepository extends JpaRepository<ProductoUnidad, ProductoUnidadId> {
}