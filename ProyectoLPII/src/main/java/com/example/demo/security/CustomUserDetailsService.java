package com.example.demo.security;

import org.springframework.security.core.userdetails.UserDetails; // Mantén esta
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.demo.entity.Usuario;
import com.example.demo.repository.UsuarioRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        // 1. Busca tu entidad Usuario como antes
        Usuario usuario = usuarioRepository.findByEmail(email); // Asume que devuelve Usuario o null

        // 2. Verifica si se encontró como antes
        if (usuario == null) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + email);
        }

        // 3. ***** CAMBIO CLAVE: Devuelve una instancia de tu CustomUserDetails *****
        return new CustomUserDetails(usuario);
    }
}