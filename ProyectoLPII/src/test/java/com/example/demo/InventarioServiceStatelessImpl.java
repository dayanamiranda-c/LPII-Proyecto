package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.demo.entity.Inventario;
import com.example.demo.entity.Inventario.InventarioId;
import com.example.demo.repository.InventarioRepository;
import com.example.demo.service.impl.InventarioServiceImpl;

class InventarioServiceTest {

    @Mock
    private InventarioRepository repo;

    @InjectMocks
    private InventarioServiceImpl service;

    private Inventario inventario;
    private InventarioId id;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        id = new InventarioId(1, 1);
        inventario = new Inventario();
        inventario.setId(id);
        inventario.setCantidad(new BigDecimal("10.000000"));
        inventario.setStockMin(new BigDecimal("5.000000"));
        inventario.setStockMax(new BigDecimal("20.000000"));
    }

    @Test
    void testListar() {
        when(repo.findAll()).thenReturn(List.of(inventario));
        List<Inventario> result = service.listar();
        
        assertEquals(0, result.get(0).getCantidad().compareTo(new BigDecimal("10.000000"))); 
        
        assertEquals(1, result.size()); 
    }

    @Test
    void testObtenerPorId() {
        when(repo.findById(id)).thenReturn(Optional.of(inventario));
        Optional<Inventario> result = service.obtenerPorId(id);
        assertTrue(result.isPresent());
        assertTrue(result.get().getCantidad().compareTo(new BigDecimal("10.000000")) == 0);
    }

    @Test
    void testGuardar() {
        when(repo.save(inventario)).thenReturn(inventario);
        Inventario result = service.guardar(inventario);
        assertNotNull(result);
        assertEquals(10, result.getCantidad());
    }

    @Test
    void testEliminar() {
        doNothing().when(repo).deleteById(id);
        service.eliminar(id);
        verify(repo, times(1)).deleteById(id);
    }
}
