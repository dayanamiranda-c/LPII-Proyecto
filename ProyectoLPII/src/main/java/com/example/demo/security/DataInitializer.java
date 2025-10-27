package com.example.demo.security;

import java.util.HashSet;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

// Importar las CLASES CORRECTAS:
import com.example.demo.entity.Usuario;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UsuarioRepository; 

@Configuration
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor con UsuarioRepository
    public DataInitializer(RoleRepository roleRepository, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional 
    public void run(String... args) throws Exception {
    	initializeUsersAndRoles();
    }

    private void initializeUsersAndRoles() {
        // 1. Ensure roles exist
        Role adminRole = findOrCreateRole("ADMIN");
        Role userRole = findOrCreateRole("USER");

        // 2. Create admin user if not exists
        if (usuarioRepository.findByEmail("admin@project.com") == null) { // Check if user exists
            Usuario adminUser = new Usuario();
            adminUser.setNombre("Administrador Principal");
            adminUser.setEmail("admin@project.com");
            // --- Encode password using the injected encoder ---
            adminUser.setPasswordHash(passwordEncoder.encode("admin123"));
            adminUser.setEnabled(true); // Ensure user is enabled

            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);
            roles.add(userRole); // Admin also has USER role
            adminUser.setRoles(roles);

            usuarioRepository.save(adminUser);
            System.out.println("-> Usuario inicial 'admin@project.com' creado.");
        } else {
             System.out.println("-> Usuario inicial 'admin@project.com' ya existe.");
        }

         // Optional: Create a regular user if needed for testing
         if (usuarioRepository.findByEmail("user@project.com") == null) {
             Usuario regularUser = new Usuario();
             regularUser.setNombre("Usuario Regular");
             regularUser.setEmail("user@project.com");
             regularUser.setPasswordHash(passwordEncoder.encode("user123"));
             regularUser.setEnabled(true);

             Set<Role> roles = new HashSet<>();
             roles.add(userRole);
             regularUser.setRoles(roles);

             usuarioRepository.save(regularUser);
             System.out.println("-> Usuario inicial 'user@project.com' creado.");
         } else {
              System.out.println("-> Usuario inicial 'user@project.com' ya existe.");
         }
    }
    
    // Función de utilidad para encontrar o crear el rol (Esta está correcta)
    private Role findOrCreateRole(String roleName) {
        return roleRepository.findByNombre(roleName)
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setNombre(roleName);
                    return roleRepository.save(newRole);
                });
    }
}