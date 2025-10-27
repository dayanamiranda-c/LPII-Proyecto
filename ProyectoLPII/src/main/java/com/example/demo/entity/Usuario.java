package com.example.demo.entity;

import jakarta.persistence.*; 
import lombok.Getter;
import lombok.Setter; // ¡ASEGÚRATE DE QUE ESTO ESTÉ PRESENTE!
import java.util.HashSet;
import java.util.Set;

import com.example.demo.security.Role; 

@Entity
@Table(name = "usuario")
@Getter
@Setter // Lombok crea setRoles()
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usuario_id") 
    private Long usuarioId; 
    
    @Column(nullable = false, length = 100)
    private String nombre;
    
    // Este campo es el que usa el repositorio y el servicio:
    @Column(nullable = false, unique = true, length = 150)
    private String email; 
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash; 
    
    @Transient 
    private String password; 
    
    // -----------------------------------------------------------------
    // ESTA RELACIÓN ES LA QUE REQUIERE EL MÉTODO setRoles()
    // -----------------------------------------------------------------
    @ManyToMany(fetch = FetchType.EAGER, cascade = {
        CascadeType.PERSIST, 
        CascadeType.MERGE    
    })
    @JoinTable(
        name = "usuario_roles", 
        joinColumns = @JoinColumn(name = "usuario_id"), 
        inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    private Set<Role> roles = new HashSet<>(); 
    
    // Si no quieres usar Lombok para el setter, debes agregar el método manualmente:
    /*
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
    */
    
    // Debes añadir el campo enabled para CustomUserDetailsService
    private boolean enabled = true;
}
