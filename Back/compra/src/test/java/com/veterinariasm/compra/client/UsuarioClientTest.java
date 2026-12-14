package com.veterinariasm.compra.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinariasm.compra.dto.UsuarioDTO;

@ExtendWith(MockitoExtension.class)
class UsuarioClientTest {

    @Mock
    private UsuarioClient usuarioClient;

    @Test
    void debeBuscarUsuarioDTOPorId() {
        UsuarioDTO usuarioFalso = new UsuarioDTO();
        usuarioFalso.setId(1);

        when(usuarioClient.finUsuarioDTO(1)).thenReturn(usuarioFalso);

        UsuarioDTO resultado = usuarioClient.finUsuarioDTO(1);

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        verify(usuarioClient, times(1)).finUsuarioDTO(1);
    }
}