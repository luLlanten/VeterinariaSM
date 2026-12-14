package com.veterinariasm.citas.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinariasm.citas.dto.ServicioDTO;

@ExtendWith(MockitoExtension.class)
class ServicioClientTest {

    @Mock
    private ServicioClient servicioClient;

    private ServicioDTO servicioFalso;

    @BeforeEach
    void setUp() {
        servicioFalso = new ServicioDTO();
        servicioFalso.setId(5);
    }

    @Test
    void debeBuscarServicioPorId() {
        when(servicioClient.findServicioDTOById(5)).thenReturn(servicioFalso);

        ServicioDTO resultado = servicioClient.findServicioDTOById(5);

        assertNotNull(resultado);
        assertEquals(5, resultado.getId());
        verify(servicioClient, times(1)).findServicioDTOById(5);
    }

    @Test
    void debeRetornarNullCuandoServicioNoExiste() {
        when(servicioClient.findServicioDTOById(99)).thenReturn(null);

        ServicioDTO resultado = servicioClient.findServicioDTOById(99);

        assertNull(resultado);
        verify(servicioClient, times(1)).findServicioDTOById(99);
    }

    @Test
    void debePropagarExcepcionCuandoFallaLlamadaFeign() {
        when(servicioClient.findServicioDTOById(10)).thenThrow(new RuntimeException("Error al consultar catalogo"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> servicioClient.findServicioDTOById(10));

        assertEquals("Error al consultar catalogo", ex.getMessage());
        verify(servicioClient, times(1)).findServicioDTOById(10);
    }
}