package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "almacen")
@Getter
@Setter
public class Almacen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer almacenId;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    private TipoAlmacen tipo;

    @Column(length = 180)
    private String direccion;

    private boolean activo = true;

    @Column(name = "ultima_actualizacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime ultimaActualizacion;

    public enum TipoAlmacen {
        PRINCIPAL,
        SECUNDARIO,
        TRANSITO
    }

}