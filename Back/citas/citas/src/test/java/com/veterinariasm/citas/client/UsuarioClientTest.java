package com.veterinariasm.citas.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinariasm.citas.dto.UsuarioDTO;

@ExtendWith(MockitoExtension.class)
class UsuarioClientTest {

    @Mock
    private UsuarioClient usuarioClient;

    private UsuarioDTO usuarioFalso;

    @BeforeEach
    void setUp() {
        usuarioFalso = new UsuarioDTO();
    }

    @Test
    void debeBuscarUsuarioPorId() {
        when(usuarioClient.findUsuarioDTOById(10)).thenReturn(usuarioFalso);

        UsuarioDTO resultado = usuarioClient.findUsuarioDTOById(10);

        assertNotNull(resultado);
        assertEquals(usuarioFalso, resultado);
        verify(usuarioClient, times(1)).findUsuarioDTOById(10);
    }

    @Test
    void debeRetornarNullCuandoUsuarioNoExiste() {
        when(usuarioClient.findUsuarioDTOById(99)).thenReturn(null);

        UsuarioDTO resultado = usuarioClient.findUsuarioDTOById(99);

        assertNull(resultado);
        verify(usuarioClient, times(1)).findUsuarioDTOById(99);
    }

    @Test
    void debePropagarExcepcionCuandoFallaLlamadaFeign() {
        when(usuarioClient.findUsuarioDTOById(10)).thenThrow(new RuntimeException("Error al consultar cliente-lobby"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> usuarioClient.findUsuarioDTOById(10));

        assertEquals("Error al consultar cliente-lobby", ex.getMessage());
        verify(usuarioClient, times(1)).findUsuarioDTOById(10);
    }
}