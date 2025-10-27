package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "unidad")
@Getter
@Setter
public class Unidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "unidad_id")
    private Integer unidadId;

    @Column(name = "codigo", nullable = false, length = 10, unique = true)
    private String codigo; // El "ID" que escribes, ej: 001, 002

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre; // Ej: Unidad, Kilogramo

    @Column(name = "abreviatura", nullable = false, length = 5, unique = true)
    private String abreviatura; // Ej: UND, KG

    @Column(name = "factor_base", nullable = false)
    private BigDecimal factorBase = BigDecimal.ONE; // Valor por defecto en Java

    @Column(name = "es_base", nullable = false)
    private boolean esBase = true; // Valor por defecto en Java
    
    // --- ¡AÑADE ESTE CAMPO QUE FALTA! ---
    @Column(name = "activo", nullable = false)
    private Boolean activo = true; // Valor por defecto en Java

    @Column(name = "ultima_actualizacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime ultimaActualizacion;

    // Lombok se encarga de los getters y setters
}