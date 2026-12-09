package com.veterinariasm.cliente_lobby.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class LoginRespuestaDTO {
    private String token;
    private Integer id;
    private String nombre;
    private String rol;
}
