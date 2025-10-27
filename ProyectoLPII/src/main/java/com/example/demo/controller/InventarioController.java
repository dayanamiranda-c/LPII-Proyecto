package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.Inventario;
import com.example.demo.entity.Inventario.InventarioId;
import com.example.demo.service.InventarioService;

@Controller
@RequestMapping("/inventario")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("inventario", inventarioService.listar());
        return "inventario/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("inventario", new Inventario());
        return "inventario/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Inventario inventario) {
        inventarioService.guardar(inventario);
        return "redirect:/inventario";
    }

    @GetMapping("/editar/{almacenId}/{productoId}")
    public String editar(@PathVariable Integer almacenId, @PathVariable Integer productoId, Model model) {
        InventarioId id = new InventarioId(almacenId, productoId);
        model.addAttribute("inventario", inventarioService.obtenerPorId(id).orElse(new Inventario()));
        return "inventario/form";
    }

    @GetMapping("/eliminar/{almacenId}/{productoId}")
    public String eliminar(@PathVariable Integer almacenId, @PathVariable Integer productoId) {
        InventarioId id = new InventarioId(almacenId, productoId);
        inventarioService.eliminar(id);
        return "redirect:/inventario";
    }
}
