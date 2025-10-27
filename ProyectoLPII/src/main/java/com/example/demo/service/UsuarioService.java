package com.example.demo.service;

import com.example.demo.entity.Usuario;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.Role; // Assuming Role entity is here
import com.example.demo.repository.RoleRepository; // Assuming RoleRepository is here
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // Import PasswordEncoder
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // For managing transactions

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RoleRepository roleRepository; // Inject RoleRepository

    @Autowired
    private PasswordEncoder passwordEncoder; // Inject PasswordEncoder

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Transactional // Add transaction management
    public Usuario guardar(Usuario usuario) {
        // --- Password Encoding ---
        // Encode password if it's a new user OR if a new password was provided
        if (usuario.getUsuarioId() == null || (usuario.getPassword() != null && !usuario.getPassword().isEmpty())) {
            if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
                // Handle error: Password cannot be empty for new user or password change
                // You might throw an exception here depending on your error handling strategy
                throw new IllegalArgumentException("Password cannot be empty for new user or when changing password.");
            }
            // Encode the plain text password from the transient field
            usuario.setPasswordHash(passwordEncoder.encode(usuario.getPassword())); // Use the encoder
        } else {
            // If it's an update and no new password provided, retain the old hash
            Usuario existingUser = usuarioRepository.findById(usuario.getUsuarioId())
                    .orElseThrow(() -> new RuntimeException("User not found for ID: " + usuario.getUsuarioId()));
            usuario.setPasswordHash(existingUser.getPasswordHash());
        }

        // --- Role Handling (Example: Assign default USER role if none specified) ---
        // This logic might vary based on your requirements (e.g., admin assigning roles)
        // If the roles set comes null from the form binding, initialize it
         if (usuario.getRoles() == null) {
            usuario.setRoles(new HashSet<>());
         }

        // Example: Ensure every user has at least the 'USER' role
        if (usuario.getUsuarioId() == null && usuario.getRoles().isEmpty()) { // Only for new users with no roles assigned
             Role userRole = roleRepository.findByNombre("USER")
                     .orElseGet(() -> {
                         Role newRole = new Role();
                         newRole.setNombre("USER");
                         return roleRepository.save(newRole);
                     });
             usuario.getRoles().add(userRole);
        }
        // If roles are managed via the form, ensure they are fetched/managed entities if needed
        // (Spring Data usually handles this if IDs are submitted correctly)

        return usuarioRepository.save(usuario);
    }

    public Optional<Usuario> obtenerPorIdOptional(Long id) { // Return Optional for better null handling
        return usuarioRepository.findById(id);
    }

    // Keep obtenerPorId returning Usuario or null if controllers expect that
    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }


    public Optional<Usuario> findByEmail(String email) {
        // Assuming your repository returns Optional<Usuario>
         Usuario user = usuarioRepository.findByEmail(email);
         return Optional.ofNullable(user);
        // If repository returns Usuario or null:
        // return Optional.ofNullable(usuarioRepository.findByEmail(email));
    }


    @Transactional
    public void eliminar(Long id) {
        // Optional: Add checks if the user exists before deleting
        if (!usuarioRepository.existsById(id)) {
             throw new RuntimeException("User not found for ID: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}