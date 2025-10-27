package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "producto")
@Getter
@Setter
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer productoId;

    @Column(nullable = false, length = 30)
    private String sku;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(length = 50)
    private String codigoBarras;

    private BigDecimal precioLista;
    private boolean activo = true;

    @Column(name = "creado_en", nullable = false, updatable = false, insertable = false)
    @Temporal(TemporalType.TIMESTAMP) // Opcional pero bueno si usas java.util.Date/Calendar
    private LocalDateTime creadoEn; // O java.util.Date si usas eso

    @Column(name = "ultima_actualizacion", nullable = false, updatable = false, insertable = false) // <-- AÑADE updatable=false, insertable=false
    @Temporal(TemporalType.TIMESTAMP) // Opcional si usas LocalDateTime
    private LocalDateTime ultimaActualizacion;
}
