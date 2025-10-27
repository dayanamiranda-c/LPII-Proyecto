package com.example.demo.controller;

import com.example.demo.entity.Unidad;
import com.example.demo.service.UnidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // ¡Importante! Usa @Controller
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; // Para validación futura
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // Para mensajes flash

import java.util.Optional;

@Controller
@RequestMapping("/unidades") // Mapeo base para la web
public class UnidadController {

    @Autowired
    private UnidadService unidadService;

    // GET /unidades -> Muestra la lista HTML
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("unidades", unidadService.listar());
        model.addAttribute("titulo", "Listado de Unidades de Medida");
        model.addAttribute("currentPage", "unidades"); // Para marcar activo en el layout
        return "unidad/lista"; // Devuelve templates/unidad/lista.html
    }

    // GET /unidades/nuevo -> Muestra el formulario HTML vacío
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("unidad", new Unidad());
        model.addAttribute("titulo", "Nueva Unidad de Medida");
        model.addAttribute("currentPage", "unidades"); 
        return "unidad/form"; // Devuelve templates/unidad/form.html
    }

    // GET /unidades/editar/{id} -> Muestra el formulario HTML con datos
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes flash) {
        Optional<Unidad> optionalUnidad = unidadService.obtenerPorId(id);
        if (optionalUnidad.isEmpty()) {
            flash.addFlashAttribute("error", "Unidad de medida no encontrada.");
            return "redirect:/unidades";
        }
        model.addAttribute("unidad", optionalUnidad.get());
        model.addAttribute("titulo", "Editar Unidad de Medida");
        model.addAttribute("currentPage", "unidades");
        return "unidad/form"; // Devuelve templates/unidad/form.html
    }

    // POST /unidades/guardar -> Procesa el formulario HTML
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Unidad unidad, BindingResult result, Model model, RedirectAttributes flash) {

        // Aquí puedes añadir validaciones con @Valid
        // if (result.hasErrors()) {
        //     model.addAttribute("titulo", (unidad.getUnidadId() == null) ? "Nueva Unidad" : "Editar Unidad");
        //     model.addAttribute("currentPage", "unidades");
        //     return "unidad/form";
        // }

        try {
            unidadService.guardar(unidad);
            flash.addFlashAttribute("success", "Unidad de medida guardada con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al guardar la unidad de medida: " + e.getMessage());
        }
        return "redirect:/unidades"; // Redirige a la lista
    }

    // GET /unidades/eliminar/{id} -> Elimina la unidad desde la web
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes flash) {
        if (unidadService.obtenerPorId(id).isEmpty()) {
            flash.addFlashAttribute("error", "Unidad de medida no encontrada.");
            return "redirect:/unidades";
        }
        try {
            unidadService.eliminar(id);
            flash.addFlashAttribute("success", "Unidad de medida eliminada con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al eliminar la unidad de medida. Puede estar en uso.");
        }
        return "redirect:/unidades"; // Redirige a la lista
    }
}