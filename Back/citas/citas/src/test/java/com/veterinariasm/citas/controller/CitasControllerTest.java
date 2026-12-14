package com.veterinariasm.citas.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.veterinariasm.citas.dto.CitaDetalleDTO;
import com.veterinariasm.citas.dto.ServicioRegistroDTO;
import com.veterinariasm.citas.model.Cita;
import com.veterinariasm.citas.model.CitaHistorial;
import com.veterinariasm.citas.service.CitaService;

@ExtendWith(MockitoExtension.class)
class CitaControllerTest {

    @Mock
    private CitaService citaService;

    @InjectMocks
    private CitaController citaController;

    private Date fechaFutura;
    private Cita citaFalsa;
    private CitaHistorial historialFalso;
    private ServicioRegistroDTO registroFalso;

    @BeforeEach
    void setUp() {
        fechaFutura = new Date(System.currentTimeMillis() + 86_400_000L);

        citaFalsa = new Cita();
        citaFalsa.setId(1);
        citaFalsa.setFecha(fechaFutura);
        citaFalsa.setVigencia(true);

        historialFalso = new CitaHistorial();
        historialFalso.setRealizada(false);

        registroFalso = new ServicioRegistroDTO();
    }

    @Test
    void debeCrearCita() {
        when(citaService.linkear(10, 20)).thenReturn(registroFalso);
        when(citaService.registrarFecha(fechaFutura, registroFalso)).thenReturn(registroFalso);
        when(citaService.crearCitaServicio(registroFalso)).thenReturn(citaFalsa);

        ResponseEntity<Cita> respuesta = citaController.crearCita(10, 20, fechaFutura);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(citaFalsa, respuesta.getBody());
        verify(citaService, times(1)).linkear(10, 20);
        verify(citaService, times(1)).registrarFecha(fechaFutura, registroFalso);
        verify(citaService, times(1)).crearCitaServicio(registroFalso);
    }

    @Test
    void debeRetornarBadRequestCuandoCrearCitaLanzaExcepcion() {
        when(citaService.linkear(10, 20)).thenThrow(new RuntimeException("Error de conexión"));

        ResponseEntity<Cita> respuesta = citaController.crearCita(10, 20, fechaFutura);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    void debeGuardarHistorial() {
        when(citaService.guardarHistorial(citaFalsa)).thenReturn(historialFalso);

        ResponseEntity<CitaHistorial> respuesta = citaController.guardarHistorial(citaFalsa);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(historialFalso, respuesta.getBody());
        verify(citaService, times(1)).guardarHistorial(citaFalsa);
    }

    @Test
    void debeRetornarBadRequestCuandoGuardarHistorialFalla() {
        when(citaService.guardarHistorial(any(Cita.class))).thenThrow(new RuntimeException("Error al guardar"));

        ResponseEntity<CitaHistorial> respuesta = citaController.guardarHistorial(citaFalsa);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    void debeBuscarHistorialPorId() {
        when(citaService.buscarHistorialPorId(1)).thenReturn(historialFalso);

        ResponseEntity<CitaHistorial> respuesta = citaController.buscarHistorialPorId(1);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(historialFalso, respuesta.getBody());
        verify(citaService, times(1)).buscarHistorialPorId(1);
    }

    @Test
    void debeRetornarBadRequestCuandoBuscarHistorialPorIdFalla() {
        when(citaService.buscarHistorialPorId(99)).thenThrow(new RuntimeException("No encontrado"));

        ResponseEntity<CitaHistorial> respuesta = citaController.buscarHistorialPorId(99);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
    }

    @Test
    void debeBuscarCitaPorId() {
        when(citaService.buscarCitaPorId(1)).thenReturn(citaFalsa);

        ResponseEntity<Cita> respuesta = citaController.buscarCitaPorId(1);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(citaFalsa, respuesta.getBody());
        verify(citaService, times(1)).buscarCitaPorId(1);
    }

    @Test
    void debeRetornarBadRequestCuandoBuscarCitaPorIdFalla() {
        when(citaService.buscarCitaPorId(99)).thenThrow(new RuntimeException("No encontrada"));

        ResponseEntity<Cita> respuesta = citaController.buscarCitaPorId(99);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
    }

    @Test
    void debeBuscarCitasPorUsuario() {
        List<Cita> citas = List.of(citaFalsa);
        when(citaService.buscarCitasPorUsuario(7)).thenReturn(citas);

        ResponseEntity<List<Cita>> respuesta = citaController.buscarCitasPorUsuario(7);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(citas, respuesta.getBody());
        verify(citaService, times(1)).buscarCitasPorUsuario(7);
    }

    @Test
    void debeRetornarNoContentCuandoBuscarCitasPorUsuarioFalla() {
        when(citaService.buscarCitasPorUsuario(7)).thenThrow(new RuntimeException("Sin citas"));

        ResponseEntity<List<Cita>> respuesta = citaController.buscarCitasPorUsuario(7);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        assertNull(respuesta.getBody());
    }

    @Test
    void debeBuscarHistorialPorUsuario() {
        when(citaService.buscarHistorialPorUsuario(citaFalsa)).thenReturn(historialFalso);

        ResponseEntity<CitaHistorial> respuesta = citaController.buscarHistorialPorUsuario(citaFalsa);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(historialFalso, respuesta.getBody());
        verify(citaService, times(1)).buscarHistorialPorUsuario(citaFalsa);
    }

    @Test
    void debeRetornarBadRequestCuandoBuscarHistorialPorUsuarioFalla() {
        when(citaService.buscarHistorialPorUsuario(citaFalsa)).thenThrow(new RuntimeException("Error"));

        ResponseEntity<CitaHistorial> respuesta = citaController.buscarHistorialPorUsuario(citaFalsa);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
    }

    @Test
    void debeModificarCita() {
        doNothing().when(citaService).modificarCita(citaFalsa);

        ResponseEntity<Void> respuesta = citaController.modificarCita(citaFalsa);

        assertEquals(HttpStatus.ACCEPTED, respuesta.getStatusCode());
        verify(citaService, times(1)).modificarCita(citaFalsa);
    }

    @Test
    void debeRetornarNotFoundCuandoModificarCitaFalla() {
        doThrow(new RuntimeException("No existe")).when(citaService).modificarCita(citaFalsa);

        ResponseEntity<Void> respuesta = citaController.modificarCita(citaFalsa);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
    }

    @Test
    void debeEliminarCita() {
        doNothing().when(citaService).eliminarCita(1);

        ResponseEntity<Void> respuesta = citaController.eliminarCita(1);

        assertEquals(HttpStatus.NO_CONTENT, respuesta.getStatusCode());
        verify(citaService, times(1)).eliminarCita(1);
    }

    @Test
    void debeRetornarNotFoundCuandoEliminarCitaFalla() {
        doThrow(new RuntimeException("No se puede eliminar")).when(citaService).eliminarCita(1);

        ResponseEntity<Void> respuesta = citaController.eliminarCita(1);

        assertEquals(HttpStatus.NOT_FOUND, respuesta.getStatusCode());
    }

    @Test
    void debeRetornarElDetalleDeLasCitasDeUnUsuario() {
        List<CitaDetalleDTO> detalle = List.of(new CitaDetalleDTO(1, fechaFutura, true, 5));
        when(citaService.buscarDetallePorUsuario(10)).thenReturn(detalle);

        ResponseEntity<List<CitaDetalleDTO>> respuesta = citaController.buscarDetallePorUsuario(10);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertEquals(detalle, respuesta.getBody());
    }

    @Test
    void debeRetornarBadRequestCuandoElDetalleDeCitasFalla() {
        when(citaService.buscarDetallePorUsuario(99)).thenThrow(new RuntimeException("Error"));

        ResponseEntity<List<CitaDetalleDTO>> respuesta = citaController.buscarDetallePorUsuario(99);

        assertEquals(HttpStatus.BAD_REQUEST, respuesta.getStatusCode());
    }
}
