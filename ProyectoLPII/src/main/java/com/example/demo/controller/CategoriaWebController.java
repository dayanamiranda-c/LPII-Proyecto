package com.example.demo.controller;

import com.example.demo.entity.Categoria;
import com.example.demo.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // ¡Importante! Usa @Controller
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

// Anotación @Controller para devolver vistas HTML
@Controller
// Mapeo base DIFERENTE al de la API
@RequestMapping("/categorias")
public class CategoriaWebController {

    @Autowired
    private CategoriaService categoriaService;

    // GET /categorias -> Muestra la lista HTML
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listar());
        model.addAttribute("titulo", "Listado de Categorías");
        model.addAttribute("currentPage", "categorias"); // Para marcar activo en el layout
        return "categoria/lista"; // Devuelve la plantilla lista.html
    }

    // GET /categorias/nuevo -> Muestra el formulario HTML vacío
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("categoria", new Categoria());
        model.addAttribute("titulo", "Nueva Categoría");
        model.addAttribute("currentPage", "categorias"); // Mantiene activa la sección
        return "categoria/form"; // Devuelve la plantilla form.html
    }

    // GET /categorias/editar/{id} -> Muestra el formulario HTML con datos
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes flash) {
        Optional<Categoria> optionalCategoria = categoriaService.obtenerPorId(id);
        if (optionalCategoria.isEmpty()) {
            flash.addFlashAttribute("error", "Categoría no encontrada.");
            return "redirect:/categorias";
        }
        model.addAttribute("categoria", optionalCategoria.get());
        model.addAttribute("titulo", "Editar Categoría");
        model.addAttribute("currentPage", "categorias"); // Mantiene activa la sección
        return "categoria/form"; // Devuelve la plantilla form.html
    }

    // POST /categorias/guardar -> Procesa el formulario HTML
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria, BindingResult result, Model model, RedirectAttributes flash) {

        // Aquí podrías añadir validaciones con @Valid
        // if (result.hasErrors()) {
        //     model.addAttribute("titulo", (categoria.getCategoriaId() == null) ? "Nueva Categoría" : "Editar Categoría");
        //     model.addAttribute("currentPage", "categorias");
        //     return "categoria/form";
        // }

        try {
            categoriaService.guardar(categoria);
            flash.addFlashAttribute("success", "Categoría guardada con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al guardar la categoría: " + e.getMessage());
            // Opcional: devolver al formulario
            // model.addAttribute("titulo", (categoria.getCategoriaId() == null) ? "Nueva Categoría" : "Editar Categoría");
            // model.addAttribute("currentPage", "categorias");
            // return "categoria/form";
        }
        return "redirect:/categorias"; // Redirige a la lista
    }

    // GET /categorias/eliminar/{id} -> Elimina la categoría desde la web
    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes flash) {
        if (categoriaService.obtenerPorId(id).isEmpty()) {
            flash.addFlashAttribute("error", "Categoría no encontrada.");
            return "redirect:/categorias";
        }
        try {
            categoriaService.eliminar(id);
            flash.addFlashAttribute("success", "Categoría eliminada con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al eliminar la categoría. Puede estar en uso.");
        }
        return "redirect:/categorias"; // Redirige a la lista
    }
}