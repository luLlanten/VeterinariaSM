package com.veterinariasm.compra.model;

import java.util.Date;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor
@Entity  
@Table (name = "boleta")
@Schema (description = "Guarda los datos de compra del carrito, incluyendo la fecha")
public class Boleta {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Schema (description = "id de la boleta")
    private Integer id;

    @Column (nullable = false)
    @Schema (description = "fecha de la boleta")
    private Date fecha;

    @Column
    @Schema (description = "total pagado; se guarda aqui porque el carrito se vacia despues de comprar")
    private Double total;

    @Column
    @Schema (description = "cantidad de productos comprados (el carrito se vacia despues de comprar)")
    private Integer cantidad;
    @ManyToOne
    @JoinColumn(name = "id_carrito")
    @Schema (description = "id del carrito")
    private Carrito carrito;
}
