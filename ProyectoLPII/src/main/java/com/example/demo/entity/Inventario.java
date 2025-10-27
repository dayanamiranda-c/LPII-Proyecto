package com.example.demo.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "inventario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Inventario {

    @EmbeddedId
    private InventarioId id;

    private BigDecimal cantidad;

    @Column(name = "stock_min")
    private BigDecimal stockMin;

    @Column(name = "stock_max")
    private BigDecimal stockMax;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    @Embeddable
    @Getter
    @Setter
    @NoArgsConstructor
    public static class InventarioId implements Serializable {
    	
    	private static final long serialVersionUID = 1L;
        @Column(name = "almacen_id")
        private Integer almacenId;

        @Column(name = "producto_id")
        private Integer productoId;


        public InventarioId(Integer almacenId, Integer productoId) {
            this.almacenId = almacenId;
            this.productoId = productoId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof InventarioId)) return false;
            InventarioId that = (InventarioId) o;
            return almacenId.equals(that.almacenId) &&
                   productoId.equals(that.productoId);
        }

        @Override
        public int hashCode() {
            return almacenId.hashCode() + productoId.hashCode();
        }
    }
}