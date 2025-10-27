package com.example.demo.restcontroller;

import com.example.demo.entity.Usuario;
import com.example.demo.security.Role; // Adjust import
import com.example.demo.repository.RoleRepository; // Adjust import
import com.example.demo.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder; // If creating/updating passwords here
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioRestController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RoleRepository roleRepository; // Needed to manage roles

    // Inject PasswordEncoder ONLY if you allow password setting/resetting via API
    // Be extremely cautious with this.
    @Autowired(required = false) // Make it optional if not setting passwords via API
    private PasswordEncoder passwordEncoder;

    // GET all - Be careful about exposing user lists and sensitive data
    @GetMapping
    public List<Usuario> listar() {
        List<Usuario> usuarios = usuarioService.listar();
        // **IMPORTANT:** Avoid sending password hash in the response
        usuarios.forEach(u -> u.setPasswordHash(null)); // Clear hash before sending
        usuarios.forEach(u -> u.setPassword(null)); // Clear transient password field too
        return usuarios;
    }

    // GET by ID
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        return usuarioService.obtenerPorIdOptional(id)
                .map(usuario -> {
                    // **IMPORTANT:** Avoid sending password hash
                    usuario.setPasswordHash(null);
                    usuario.setPassword(null);
                    return ResponseEntity.ok(usuario);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // POST - Create User (Consider if this should be allowed via API vs. a dedicated registration endpoint)
    @PostMapping
    public ResponseEntity<Usuario> crear(@RequestBody Usuario usuario) {
        if (usuario.getUsuarioId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be null for creation");
        }
        if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required for new user");
        }
         if (usuario.getEmail() == null || usuario.getEmail().isEmpty() || usuarioService.findByEmail(usuario.getEmail()).isPresent()) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid and unique email is required");
         }

        // Handle roles provided in the request body (e.g., by name or ID)
        // This assumes roles are sent as a Set<Role> with just IDs or names
         Set<Role> rolesManaged = resolveRoles(usuario.getRoles());
         usuario.setRoles(rolesManaged);


        // Hash password using the service's logic (preferred)
        Usuario nuevoUsuario;
        try {
            nuevoUsuario = usuarioService.guardar(usuario); // Service handles hashing
        } catch (Exception e) {
             // Log exception
             throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error creating user: " + e.getMessage());
        }


        // Avoid sending password hash back
        nuevoUsuario.setPasswordHash(null);
        nuevoUsuario.setPassword(null);

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }

    // PUT - Update User
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id, @RequestBody Usuario usuarioRequest) {
        if (usuarioRequest.getUsuarioId() != null && !usuarioRequest.getUsuarioId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID in path must match ID in body");
        }

        Optional<Usuario> existenteOpt = usuarioService.obtenerPorIdOptional(id);
        if (!existenteOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Usuario usuarioExistente = existenteOpt.get();

        // Update allowed fields (e.g., nombre, enabled status, roles)
        usuarioExistente.setNombre(usuarioRequest.getNombre());
        usuarioExistente.setEnabled(usuarioRequest.isEnabled()); // Allow enabling/disabling

        // Handle email change carefully - check uniqueness if changed
        if (usuarioRequest.getEmail() != null && !usuarioRequest.getEmail().equals(usuarioExistente.getEmail())) {
            if (usuarioService.findByEmail(usuarioRequest.getEmail()).isPresent()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
            }
            usuarioExistente.setEmail(usuarioRequest.getEmail());
        }


        // Handle Roles update
        Set<Role> rolesManaged = resolveRoles(usuarioRequest.getRoles());
        usuarioExistente.setRoles(rolesManaged);

        // --- Password Update (Handle with extreme caution via API) ---
        // Only update password if a *new* non-empty password is provided in the transient field
        if (passwordEncoder != null && usuarioRequest.getPassword() != null && !usuarioRequest.getPassword().isEmpty()) {
             usuarioExistente.setPasswordHash(passwordEncoder.encode(usuarioRequest.getPassword()));
        }
        // If password field is null/empty in request, the existing hash is retained by the service logic implicitly if called
        // OR explicitly set it here: usuarioExistente.setPasswordHash(usuarioExistente.getPasswordHash());

        // Save using the service (it might re-apply password logic, ensure consistency)
        // Better: create a dedicated update method in service?
        Usuario usuarioActualizado;
         try {
             // Re-fetch roles just before saving if necessary, or ensure service handles it
             usuarioActualizado = usuarioService.guardar(usuarioExistente); // Use service to save
         } catch (Exception e) {
             // Log exception
              throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error updating user: " + e.getMessage());
         }


        // Avoid sending password hash back
        usuarioActualizado.setPasswordHash(null);
        usuarioActualizado.setPassword(null);

        return ResponseEntity.ok(usuarioActualizado);
    }


    // DELETE User
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!usuarioService.obtenerPorIdOptional(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }
        try {
            // Add checks: Cannot delete self? Cannot delete last admin?
            usuarioService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
             // Log exception
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error deleting user.");
        }
    }

    // Helper to fetch managed Role entities from IDs or Names provided in request
    private Set<Role> resolveRoles(Set<Role> requestedRoles) {
        if (requestedRoles == null || requestedRoles.isEmpty()) {
            return new HashSet<>(); // Return empty set if none requested
        }

        return requestedRoles.stream()
            .map(role -> {
                // Try finding by ID first, then by name
                if (role.getRolId() != null) {
                    return roleRepository.findById(role.getRolId())
                           .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Role not found with ID: " + role.getRolId()));
                } else if (role.getNombre() != null) {
                    return roleRepository.findByNombre(role.getNombre())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role not found with name: " + role.getNombre()));
                } else {
                     throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must have either ID or Name");
                }
            })
            .collect(Collectors.toSet());
    }

}