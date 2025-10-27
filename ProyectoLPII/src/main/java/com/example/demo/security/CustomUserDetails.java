package com.example.demo.security; // O donde prefieras

import com.example.demo.entity.Usuario; // Importa tu entidad
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

public class CustomUserDetails implements UserDetails {

    private final Usuario usuario; // Guarda la entidad completa

    public CustomUserDetails(Usuario usuario) {
        this.usuario = usuario;
    }

    // Método para acceder al nombre
    public String getNombre() {
         return usuario.getNombre();
    }

    // --- Métodos requeridos por UserDetails ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Mapea los roles de tu entidad a GrantedAuthority
        return usuario.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getNombre()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        // Devuelve el HASH de la contraseña
        return usuario.getPasswordHash();
    }

    @Override
    public String getUsername() {
        // Usa el email como username para Spring Security
        return usuario.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // O implementa lógica si tienes expiración
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // O implementa lógica de bloqueo
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // O implementa lógica de expiración de credenciales
    }

    @Override
    public boolean isEnabled() {
        // Usa el campo 'enabled' de tu entidad
        return usuario.isEnabled();
    }

    // Opcional: Método para obtener la entidad Usuario completa si la necesitas en otro lugar
    public Usuario getUsuario() {
        return usuario;
    }
}