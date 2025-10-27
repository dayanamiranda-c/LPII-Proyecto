package com.example.demo.security;

import java.util.Set;

import org.hibernate.annotations.NaturalId;

import com.example.demo.entity.Usuario; // ¡IMPORTANTE: Importar la entidad correcta!
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "rol")
@Getter
@Setter
public class Role {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rol_id")
    private Long rolId; 

    @NaturalId 
    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    // CAMBIO: La relación debe apuntar a la entidad real: com.example.demo.entity.Usuario
    @ManyToMany(mappedBy = "roles")
    @JsonIgnore
    private Set<Usuario> usuarios; // Usamos 'usuarios' en plural
}
