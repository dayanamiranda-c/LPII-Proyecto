package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Inventario;
import com.example.demo.entity.Inventario.InventarioId;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, InventarioId> {
}