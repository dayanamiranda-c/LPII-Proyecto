package com.example.demo.controller;

import com.example.demo.entity.Producto;
import com.example.demo.service.ProductoService;
import com.example.demo.service.CategoriaService; // Import CategoriaService

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; // For validation
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; // For flash messages

// Assuming you might add validation later
// import jakarta.validation.Valid;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService; // Inject CategoriaService

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("productos", productoService.listar());
        model.addAttribute("titulo", "Listado de Productos"); // Add title
        return "producto/lista";
    }

    private void cargarListasParaFormulario(Model model) {
         model.addAttribute("categorias", categoriaService.listar()); // Load categorias
         // Add other lists if needed (e.g., Unidades if managed here)
    }


    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("producto", new Producto());
        cargarListasParaFormulario(model); // Load necessary lists for the form
        model.addAttribute("titulo", "Nuevo Producto");
        return "producto/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes flash) {
        Optional<Producto> optionalProducto = productoService.obtenerPorId(id);
        if (!optionalProducto.isPresent()) {
            flash.addFlashAttribute("error", "Producto no encontrado.");
            return "redirect:/productos";
        }
        model.addAttribute("producto", optionalProducto.get());
        cargarListasParaFormulario(model); // Load lists for the form
        model.addAttribute("titulo", "Editar Producto");
        return "producto/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute /*@Valid*/ Producto producto, BindingResult result, Model model, RedirectAttributes flash) {

        // if (result.hasErrors()) {
        //     model.addAttribute("titulo", (producto.getProductoId() == null) ? "Nuevo Producto" : "Editar Producto");
        //     cargarListasParaFormulario(model); // Reload lists if validation fails
        //     return "producto/form";
        // }

        try {
            productoService.guardar(producto);
            flash.addFlashAttribute("success", "Producto guardado con éxito.");
        } catch (Exception e) {
             // Log the exception e
             flash.addFlashAttribute("error", "Error al guardar el producto: " + e.getMessage());
             // Optionally return to form with error message
             // model.addAttribute("titulo", (producto.getProductoId() == null) ? "Nuevo Producto" : "Editar Producto");
             // cargarListasParaFormulario(model);
             // return "producto/form";
        }

        return "redirect:/productos";
    }


    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes flash) {
         if (!productoService.obtenerPorId(id).isPresent()) {
             flash.addFlashAttribute("error", "Producto no encontrado.");
             return "redirect:/productos";
         }
        try {
            productoService.eliminar(id);
            flash.addFlashAttribute("success", "Producto eliminado con éxito.");
        } catch (Exception e) {
             // Log the exception e
             // Handle potential constraint violation errors gracefully
             flash.addFlashAttribute("error", "Error al eliminar el producto. Puede estar en uso.");
        }
        return "redirect:/productos";
    }
}
