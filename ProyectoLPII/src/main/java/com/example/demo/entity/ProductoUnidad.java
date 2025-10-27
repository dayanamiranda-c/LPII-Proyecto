package com.example.demo.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "producto_unidad")
@Getter
@Setter
public class ProductoUnidad {
    
    @EmbeddedId
    private ProductoUnidadId id;
    
 // Relación ManyToOne para acceder a la data de Producto
    @ManyToOne
    @MapsId("productoId") // Mapea este campo a la clave compuesta 'productoId'
    @JoinColumn(name = "producto_id")
    private Producto producto;
    
 // Relación ManyToOne para acceder a la data de Unidad
    @ManyToOne
    @MapsId("unidadId") // Mapea este campo a la clave compuesta 'unidadId'
    @JoinColumn(name = "unidad_id")
    private Unidad unidad;

    // Cambiado de double a BigDecimal
    private BigDecimal factor; 
    
    // Cambiado de double a BigDecimal
    private boolean esBase;
    
    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    // Clave Compuesta Corregida
    @Embeddable // Anotación obligatoria
    @Getter
    @Setter
    public static class ProductoUnidadId implements Serializable { // Debe ser static

        private static final long serialVersionUID = 1L; // Recomendado

        // Mapeo directo a los campos de la tabla
        @Column(name = "producto_id")
        private Integer productoId; 
        
        @Column(name = "unidad_id")
        private Integer unidadId;

        // Métodos obligatorios
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ProductoUnidadId that = (ProductoUnidadId) o;
            return productoId.equals(that.productoId) &&
                   unidadId.equals(that.unidadId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(productoId, unidadId);
        }
    }
}
