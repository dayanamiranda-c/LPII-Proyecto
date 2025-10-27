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

import com.example.demo.entity.Categoria;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.service.impl.CategoriaServiceImpl;

class CategoriaServiceTest {

    @Mock
    private CategoriaRepository repo;

    @InjectMocks
    private CategoriaServiceImpl service;

    private Categoria categoria;
    
    // Define el ID como Short para que sea consistente
    private final Integer CATEGORIA_ID = 1; 

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        categoria = new Categoria();
        // CORRECCIÓN 1: Asegura que el setter exista y acepta Short (o haz un cast)
        // Usaremos el setter correcto que debe ser setCategoriaId
        // Si tu setter espera un Short, el valor debe ser un Short (1).
        categoria.setCategoriaId(CATEGORIA_ID); 
        categoria.setNombre("Categoria A");
    }

    @Test
    void testListar() {
        when(repo.findAll()).thenReturn(List.of(categoria));
        List<Categoria> result = service.listar();
        assertEquals(1, result.size());
        assertEquals("Categoria A", result.get(0).getNombre());
    }

    @Test
    void testObtenerPorId() {
        // CORRECCIÓN 2: Asegura que findById espera Short
        when(repo.findById(CATEGORIA_ID)).thenReturn(Optional.of(categoria)); 
        
        // CORRECCIÓN 3: El método del servicio espera Short
        Optional<Categoria> result = service.obtenerPorId(CATEGORIA_ID);
        assertTrue(result.isPresent());
        assertEquals("Categoria A", result.get().getNombre());
    }

    @Test
    void testGuardar() {
        when(repo.save(categoria)).thenReturn(categoria);
        Categoria result = service.guardar(categoria);
        assertNotNull(result);
        assertEquals("Categoria A", result.getNombre());
    }

    @Test
    void testEliminar() {
        // CORRECCIÓN 4: deleteById espera Short
        doNothing().when(repo).deleteById(CATEGORIA_ID);
        
        // CORRECCIÓN 5: El método del servicio espera Short
        service.eliminar(CATEGORIA_ID);
        
        verify(repo, times(1)).deleteById(CATEGORIA_ID);
    }
}
