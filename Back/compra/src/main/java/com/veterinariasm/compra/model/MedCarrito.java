package com.veterinariasm.compra.model;

import com.veterinariasm.compra.dto.MedicamentoDTO;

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
@NoArgsConstructor 
@AllArgsConstructor 
@Entity 
@Table (name = "med_carrito")
@Schema (description = "llamara al id de medicamento y de carrito")
public class MedCarrito {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Schema (description = "id propia de la fila del carrito")
    private Integer id;

    @Embedded 
    @AttributeOverrides({
        @AttributeOverride (name = "id", column = @Column (name = "medicamento_id")),
        @AttributeOverride (name = "precio", column = @Column (name = "precio"))
    })
    @Schema (description = "id y precio del medicamento")
    private MedicamentoDTO medicamentoDTO;

    @ManyToOne 
    @JoinColumn (name="carrito_id")
    @Schema (description = "id del carrito")
    private Carrito carrito;

}
