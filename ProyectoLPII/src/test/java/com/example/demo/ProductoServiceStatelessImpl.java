package com.example.demo;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.example.demo.entity.Producto;
import com.example.demo.repository.ProductoRepository;
import com.example.demo.service.impl.ProductoServiceImpl;

class ProductoServiceTest {

    @Mock
    private ProductoRepository repo;

    @InjectMocks
    private ProductoServiceImpl service;

    private Producto producto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        producto = new Producto();
        producto.setProductoId(1);
        producto.setNombre("Producto A");
        producto.setSku("SKU001");
    }

    @Test
    void testListar() {
        when(repo.findAll()).thenReturn(List.of(producto));
        List<Producto> result = service.listar();
        assertEquals(1, result.size());
        assertEquals("Producto A", result.get(0).getNombre());
    }

    @Test
    void testObtenerPorId() {
        when(repo.findById(1)).thenReturn(Optional.of(producto));
        Optional<Producto> result = service.obtenerPorId(1);
        assertTrue(result.isPresent());
        assertEquals("Producto A", result.get().getNombre());
    }

    @Test
    void testGuardar() {
        when(repo.save(producto)).thenReturn(producto);
        Producto result = service.guardar(producto);
        assertNotNull(result);
        assertEquals("Producto A", result.getNombre());
    }

    @Test
    void testEliminar() {
        doNothing().when(repo).deleteById(1);
        service.eliminar(1);
        verify(repo, times(1)).deleteById(1);
    }
}
