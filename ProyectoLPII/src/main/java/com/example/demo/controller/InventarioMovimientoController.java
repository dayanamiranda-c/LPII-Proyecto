package com.example.demo.controller;

import com.example.demo.entity.InventarioMovimiento; // Asegúrate de importar la entidad
import com.example.demo.service.InventarioMovimientoService; // Importa el servicio
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/inventario/movimientos") // Define la ruta base para este controlador
public class InventarioMovimientoController {

    @Autowired
    private InventarioMovimientoService movimientoService; // Inyecta el servicio

    // Este método maneja las solicitudes GET a /inventario/movimientos
    @GetMapping
    public String listarMovimientos(Model model) {
        // Llama al servicio para obtener la lista de movimientos
        List<InventarioMovimiento> listaMovimientos = movimientoService.listarTodos();

        // Añade la lista al modelo para que la vista pueda usarla
        model.addAttribute("movimientos", listaMovimientos);
        // Añade un título para la página
        model.addAttribute("titulo", "Historial de Movimientos de Inventario");
        // Define qué página HTML (vista) se debe mostrar
        // Busca en templates/inventario/movimientos/lista.html
        return "inventario/movimientos/lista";
    }

    // --- Opcional: Métodos para Crear Nuevos Movimientos ---
    /*
    @GetMapping("/nuevo")
    public String mostrarFormularioNuevoMovimiento(Model model) {
        model.addAttribute("movimiento", new InventarioMovimiento());
        // Necesitarías cargar listas de Almacenes y Productos aquí
        // model.addAttribute("almacenes", almacenService.listar());
        // model.addAttribute("productos", productoService.listar());
        model.addAttribute("titulo", "Registrar Nuevo Movimiento");
        return "inventario/movimientos/form"; // Necesitarías crear form.html
    }

    @PostMapping("/guardar")
    public String guardarMovimiento(@ModelAttribute InventarioMovimiento movimiento, RedirectAttributes flash) {
        try {
            // Aquí iría la lógica para guardar el movimiento Y ACTUALIZAR el stock en Inventario
            // movimientoService.guardar(movimiento); // Necesitarías este método en el servicio
            flash.addFlashAttribute("success", "Movimiento registrado con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al registrar el movimiento: " + e.getMessage());
        }
        return "redirect:/inventario/movimientos";
    }
    */

}