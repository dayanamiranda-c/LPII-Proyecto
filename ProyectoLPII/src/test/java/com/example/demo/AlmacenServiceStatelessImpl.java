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

import com.example.demo.entity.Almacen;
import com.example.demo.repository.AlmacenRepository;
import com.example.demo.service.impl.AlmacenServiceImpl;

class AlmacenServiceTest {

    @Mock
    private AlmacenRepository repo;

    @InjectMocks
    private AlmacenServiceImpl service;

    private Almacen almacen;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        almacen = new Almacen();
        almacen.setAlmacenId(1);
        almacen.setNombre("Almacen A");
    }

    @Test
    void testListar() {
        when(repo.findAll()).thenReturn(List.of(almacen));
        List<Almacen> result = service.listar();
        assertEquals(1, result.size());
        assertEquals("Almacen A", result.get(0).getNombre());
    }

    @Test
    void testObtenerPorId() {
        when(repo.findById(1)).thenReturn(Optional.of(almacen));
        Optional<Almacen> result = service.obtenerPorId(1);
        assertTrue(result.isPresent());
        assertEquals("Almacen A", result.get().getNombre());
    }

    @Test
    void testGuardar() {
        when(repo.save(almacen)).thenReturn(almacen);
        Almacen result = service.guardar(almacen);
        assertNotNull(result);
        assertEquals("Almacen A", result.getNombre());
    }

    @Test
    void testEliminar() {
        doNothing().when(repo).deleteById(1);
        service.eliminar(1);
        verify(repo, times(1)).deleteById(1);
    }
}
