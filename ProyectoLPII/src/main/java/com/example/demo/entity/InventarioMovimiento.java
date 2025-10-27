package com.example.demo.entity;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventario_movimiento")
@Getter
@Setter
public class InventarioMovimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long inventarioMovimientoId;

    @Column(name = "fecha_movimiento")
    private LocalDateTime fechaMovimiento;

    @ManyToOne
    @JoinColumn(name = "almacen_id", nullable = false)
    private Almacen almacen;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento")
    private TipoMovimiento tipoMovimiento;

    private BigDecimal cantidad;
    private BigDecimal costoUnitario;

    private String referencia;
    private String usuario;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    public enum TipoMovimiento {
        ENTRADA,
        SALIDA,
        AJUSTE
    }

}
