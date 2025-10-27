package com.example.demo.controller;

import com.example.demo.entity.Usuario;
import com.example.demo.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Potentially add validation
// import jakarta.validation.Valid;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String mostrarFormularioRegistro(Model model) {
        // Renamed 'user' to 'usuario' to match form object name
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("titulo", "Crear Cuenta");
        return "registro"; // Corresponds to registro.html
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute("usuario") /*@Valid*/ Usuario usuario,
                               BindingResult result, Model model, RedirectAttributes flash) {

        // --- Basic Validation ---
        if (usuario.getNombre() == null || usuario.getNombre().isEmpty()) {
             result.rejectValue("nombre", "error.usuario", "El nombre es obligatorio.");
        }
         if (usuario.getEmail() == null || usuario.getEmail().isEmpty()) {
             result.rejectValue("email", "error.usuario", "El email es obligatorio.");
         } else {
             // Check if email already exists
             if (usuarioService.findByEmail(usuario.getEmail()).isPresent()) {
                 result.rejectValue("email", "error.usuario", "El email ya está registrado.");
             }
         }
         if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
             // Use the transient 'password' field for binding, service will hash it
             result.rejectValue("password", "error.usuario", "La contraseña es obligatoria.");
         }
         // Add password confirmation logic if needed

        if (result.hasErrors()) {
            model.addAttribute("titulo", "Crear Cuenta");
            // The 'usuario' object with errors is automatically added back to the model
            return "registro"; // Return to the registration form
        }

        try {
            // Service will hash the password and assign default roles if needed
            usuarioService.guardar(usuario);
            // Use flash attributes for messages after redirect
            flash.addFlashAttribute("successMessage", "¡Registro exitoso! Ahora puedes iniciar sesión.");
            return "redirect:/login"; // Redirect to login page on success
        } catch (Exception e) {
             // Log the exception e
             model.addAttribute("titulo", "Crear Cuenta");
             // Add a general error message to the model to display on the form
             model.addAttribute("errorMessage", "Error al registrar el usuario: " + e.getMessage());
            return "registro"; // Stay on registration page on error
        }
    }
}