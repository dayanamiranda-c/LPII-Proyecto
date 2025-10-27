package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order; // Import Order
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer; // Import AbstractHttpConfigurer
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults; // Import for CSRF default

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // --- SecurityFilterChain para la API (Prioridad 1) ---
    @Bean
    @Order(1) // Prioridad más alta para que coincida primero con /api/**
    public SecurityFilterChain apiFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**") // Aplica esta configuración SOLO a rutas /api/**
            .authorizeHttpRequests(authz -> authz
                .anyRequest().authenticated() // Todas las rutas API requieren autenticación
            )
            .httpBasic(withDefaults()) // Habilita Basic Authentication para la API
            .csrf(AbstractHttpConfigurer::disable); // DESHABILITA CSRF *SOLO* para /api/**
        return http.build();
    }

    // --- SecurityFilterChain para el resto de la aplicación (Prioridad 2) ---
    @Bean
    @Order(2) // Menor prioridad, se aplica si no coincide con /api/**
    public SecurityFilterChain formLoginFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                // --- Permite acceso libre a estas rutas ---
                .requestMatchers(
                    "/css/**", "/js/**", "/images/**", "/webjars/**", // Recursos estáticos
                    "/login",              // Página de login
                    "/registro",           // Página de registro (GET) <--- ¡IMPORTANTE!
                    "/registro/guardar",  // Procesamiento del registro (POST) <--- ¡IMPORTANTE!
                    "/"                   // Página de inicio
                ).permitAll()
                // --- Requiere autenticación para estas otras rutas ---
                 .requestMatchers(
                     "/categorias/**", "/productos/**", "/almacenes/**",
                     "/unidades/**", "/inventario/**", "/usuarios/**"
                 ).hasAnyAuthority("ADMIN", "USER")
                // --- Cualquier otra solicitud requiere autenticación ---
                .anyRequest().authenticated()
            )
            .formLogin(form -> form // Configuración del Form Login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout // Configuración del Logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .csrf(withDefaults()); // CSRF HABILITADO (importante para web)
        return http.build();
    }
}