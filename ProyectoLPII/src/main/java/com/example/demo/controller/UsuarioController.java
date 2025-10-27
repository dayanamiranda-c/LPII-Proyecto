package com.example.demo.controller;

import com.example.demo.entity.Usuario;
import com.example.demo.security.Role; // Adjust import
import com.example.demo.repository.RoleRepository; // Adjust import
import com.example.demo.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RoleRepository roleRepository;

    private void cargarRolesDisponibles(Model model) {
        model.addAttribute("rolesDisponibles", roleRepository.findAll());
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("titulo", "Listado de Usuarios");
        return "usuario/lista"; // Should be usuario/lista.html
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        cargarRolesDisponibles(model); // Load roles for the form
        model.addAttribute("titulo", "Nuevo Usuario");
        return "usuario/form"; // Should be usuario/form.html
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        Optional<Usuario> optionalUsuario = usuarioService.obtenerPorIdOptional(id);
        if (!optionalUsuario.isPresent()) {
            flash.addFlashAttribute("error", "Usuario no encontrado.");
            return "redirect:/usuarios";
        }
        Usuario usuario = optionalUsuario.get();
        // The password hash should NOT be sent to the form. Clear the transient password field.
        usuario.setPassword("");
        model.addAttribute("usuario", usuario);
        cargarRolesDisponibles(model); // Load roles for the form
        model.addAttribute("titulo", "Editar Usuario");
        return "usuario/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Usuario usuario, BindingResult result, Model model, RedirectAttributes flash,
                          @RequestParam(value = "selectedRoles", required = false) List<Long> selectedRoles) { // Capture selected role IDs

        // Basic validation example (add more as needed)
        if (usuario.getEmail() == null || usuario.getEmail().isEmpty()) {
            result.rejectValue("email", "error.usuario", "El email es obligatorio.");
        }
        // For new users, password is required
        if (usuario.getUsuarioId() == null && (usuario.getPassword() == null || usuario.getPassword().isEmpty())) {
             result.rejectValue("password", "error.usuario", "La contraseña es obligatoria para nuevos usuarios.");
        }

         // Handle Role selection
         Set<Role> roles = new HashSet<>();
         if (selectedRoles != null && !selectedRoles.isEmpty()) {
             roles = selectedRoles.stream()
                                  .map(roleId -> roleRepository.findById(roleId)
                                         .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + roleId)))
                                  .collect(Collectors.toSet());
         }
         // Important: Set the roles fetched from DB onto the user object BEFORE saving
         usuario.setRoles(roles);


        if (result.hasErrors()) {
            model.addAttribute("titulo", (usuario.getUsuarioId() == null) ? "Nuevo Usuario" : "Editar Usuario");
            cargarRolesDisponibles(model); // Reload roles
            return "usuario/form";
        }


        try {
            usuarioService.guardar(usuario);
            flash.addFlashAttribute("success", "Usuario guardado con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al guardar el usuario: " + e.getMessage());
            // Optional: return to form
            // model.addAttribute("titulo", (usuario.getUsuarioId() == null) ? "Nuevo Usuario" : "Editar Usuario");
            // cargarRolesDisponibles(model);
            // return "usuario/form";
        }

        return "redirect:/usuarios";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
         if (!usuarioService.obtenerPorIdOptional(id).isPresent()) {
             flash.addFlashAttribute("error", "Usuario no encontrado.");
             return "redirect:/usuarios";
         }
        try {
            // Optional: Add check to prevent deleting the currently logged-in user or the last admin
            usuarioService.eliminar(id);
            flash.addFlashAttribute("success", "Usuario eliminado con éxito.");
        } catch (Exception e) {
            flash.addFlashAttribute("error", "Error al eliminar el usuario: " + e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
