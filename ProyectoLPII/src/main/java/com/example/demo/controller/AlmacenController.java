package com.example.demo.controller;

import com.example.demo.entity.Almacen;
import com.example.demo.service.AlmacenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // NECESARIO
import org.springframework.dao.DataIntegrityViolationException; // NECESARIO para unicidad

import java.util.Optional;

@Controller
@RequestMapping("/almacenes")
public class AlmacenController {

    @Autowired
    private AlmacenService almacenService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("almacenes", almacenService.listar());
        model.addAttribute("titulo", "Listado de Almacenes");
        model.addAttribute("currentPage", "almacenes"); 
        return "almacen/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("almacen", new Almacen());
        model.addAttribute("titulo", "Nuevo Almacén");
        model.addAttribute("currentPage", "almacenes"); 
        return "almacen/form";
    }

    // [MODIFICADO] Implementa try-catch para manejar el error de Duplicado
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Almacen almacen, RedirectAttributes flash) {
        try {
            almacenService.guardar(almacen);
            flash.addFlashAttribute("success", "Almacén guardado con éxito.");
        } catch (DataIntegrityViolationException e) {
            // Captura la excepción cuando la base de datos detecta un índice único duplicado (nombre)
            flash.addFlashAttribute("error", 
                "Error: Ya existe un almacén con el nombre '" + almacen.getNombre() + "'. El nombre debe ser único."
            );
            // Si es un error de duplicado, redirige al formulario nuevo para que el usuario corrija el nombre
            if (almacen.getAlmacenId() == null) {
                return "redirect:/almacenes/nuevo"; 
            } else {
                 return "redirect:/almacenes/editar/" + almacen.getAlmacenId();
            }
        } catch (Exception e) {
            // Para cualquier otro error inesperado (NullPointer, etc.)
            flash.addFlashAttribute("error", "Error inesperado al guardar: " + e.getMessage());
            // Mantener el flujo al listado
        }
        return "redirect:/almacenes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes flash) {
        Optional<Almacen> optionalAlmacen = almacenService.obtenerPorId(id);

        if (optionalAlmacen.isEmpty()) {
            flash.addFlashAttribute("error", "Almacén no encontrado.");
            return "redirect:/almacenes";
        }
        
        model.addAttribute("almacen", optionalAlmacen.get());
        model.addAttribute("titulo", "Editar Almacén");
        model.addAttribute("currentPage", "almacenes"); 
        return "almacen/form";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes flash) {
        try {
            almacenService.eliminar(id);
            flash.addFlashAttribute("success", "Almacén eliminado con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al eliminar el almacén. Puede estar en uso.");
        }
        return "redirect:/almacenes";
    }
}