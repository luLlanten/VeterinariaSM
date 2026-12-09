package com.veterinariasm.compra.model;

import com.veterinariasm.compra.dto.ServicioDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
@Entity 
@Table (name = "ser_carrito")
@Schema (description = "servicio que se solicito")
public class SerCarrito {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Schema (description = "id propia de la fila del carrito")
    private Integer id;

    @Embedded 
    @AttributeOverrides({
        @AttributeOverride (name = "id", column = @Column (name = "servicio_id")),
        @AttributeOverride (name = "precio", column = @Column (name = "precio"))
    })
    @Schema (description = "id y precio del servicio")
    private ServicioDTO servicioDTO;

    @ManyToOne 
    @JoinColumn (name="carrito_id")
    @Schema (description = "id del carrito")
    private Carrito carrito;

}
