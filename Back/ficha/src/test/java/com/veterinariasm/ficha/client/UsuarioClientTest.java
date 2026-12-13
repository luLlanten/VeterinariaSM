package com.veterinariasm.ficha.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinariasm.ficha.dto.UsuarioDTO;

@ExtendWith(MockitoExtension.class)
class UsuarioClientTest {

    @Mock
    private UsuarioClient usuarioClient;

    @Test
    void debeBuscarUsuarioDTOPorId() {
        UsuarioDTO usuarioFalso = new UsuarioDTO();
        usuarioFalso.setId(10);

        when(usuarioClient.findUsuarioDTOById(10)).thenReturn(usuarioFalso);

        UsuarioDTO resultado = usuarioClient.findUsuarioDTOById(10);

        assertNotNull(resultado);
        assertEquals(10, resultado.getId());
        verify(usuarioClient, times(1)).findUsuarioDTOById(10);
    }
}