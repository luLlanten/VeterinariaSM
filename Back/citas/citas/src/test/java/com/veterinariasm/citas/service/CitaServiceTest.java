package com.veterinariasm.citas.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinariasm.citas.client.ServicioClient;
import com.veterinariasm.citas.client.UsuarioClient;
import com.veterinariasm.citas.dto.ServicioDTO;
import com.veterinariasm.citas.dto.ServicioRegistroDTO;
import com.veterinariasm.citas.dto.UsuarioDTO;
import com.veterinariasm.citas.model.Cita;
import com.veterinariasm.citas.model.CitaHistorial;
import com.veterinariasm.citas.model.CitaServicio;
import com.veterinariasm.citas.repo.CitaHistorialRepo;
import com.veterinariasm.citas.repo.CitaRepo;
import com.veterinariasm.citas.repo.CitaServicioRepo;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepo citaRepo;

    @Mock
    private CitaServicioRepo citaServicioRepo;

    @Mock
    private CitaHistorialRepo citaHistorialRepo;

    @Mock
    private UsuarioClient usuarioClient;

    @Mock
    private ServicioClient servicioClient;

    @InjectMocks
    private CitaService citaService;

    private Date fechaFutura;
    private Date fechaPasada;
    private Cita citaFalsa;

    @BeforeEach
    void setUp() {
        long ahora = System.currentTimeMillis();
        fechaFutura = new Date(ahora + 86_400_000L);
        fechaPasada = new Date(ahora - 86_400_000L);

        citaFalsa = new Cita();
        citaFalsa.setId(1);
        citaFalsa.setFecha(fechaFutura);
        citaFalsa.setVigencia(true);
    }

    @Test
    void debeCrearCitaServicio() {
        ServicioDTO servicioDTO = new ServicioDTO();
        servicioDTO.setId(5);

        ServicioRegistroDTO registroDTO = new ServicioRegistroDTO();
        registroDTO.setServicio(servicioDTO);
        registroDTO.setFecha(fechaFutura);

        when(citaServicioRepo.save(any(CitaServicio.class))).thenAnswer(inv -> inv.getArgument(0));
        when(citaRepo.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.crearCitaServicio(registroDTO);

        assertNotNull(resultado);
        assertTrue(resultado.getVigencia());
        assertEquals(fechaFutura, resultado.getFecha());
        verify(citaServicioRepo, times(1)).save(any(CitaServicio.class));
        verify(citaRepo, times(1)).save(any(Cita.class));
    }

    @Test
    void debeLinkearUsuarioYServicio() {
        UsuarioDTO usuarioDTO = new UsuarioDTO();
        ServicioDTO servicioDTO = new ServicioDTO();

        when(usuarioClient.findUsuarioDTOById(10)).thenReturn(usuarioDTO);
        when(servicioClient.findServicioDTOById(20)).thenReturn(servicioDTO);

        ServicioRegistroDTO resultado = citaService.linkear(10, 20);

        assertNotNull(resultado);
        assertEquals(usuarioDTO, resultado.getUsuario());
        assertEquals(servicioDTO, resultado.getServicio());
        verify(usuarioClient, times(1)).findUsuarioDTOById(10);
        verify(servicioClient, times(1)).findServicioDTOById(20);
    }

    @Test
    void debeRegistrarFechaEnRegistroDTO() {
        ServicioRegistroDTO registroDTO = new ServicioRegistroDTO();

        ServicioRegistroDTO resultado = citaService.registrarFecha(fechaFutura, registroDTO);

        assertSame(registroDTO, resultado);
        assertEquals(fechaFutura, resultado.getFecha());
    }

    @Test
    void debeGuardarHistorial() {
        when(citaHistorialRepo.save(any(CitaHistorial.class))).thenAnswer(inv -> inv.getArgument(0));

        CitaHistorial historial = citaService.guardarHistorial(citaFalsa);

        assertNotNull(historial);
        assertNotNull(historial.getFecha_registro());
        assertEquals(fechaFutura, historial.getFecha_cita());
        assertFalse(historial.getRealizada());
        verify(citaHistorialRepo, times(1)).save(any(CitaHistorial.class));
    }

    @Test
    void debeBuscarHistorialPorId() {
        CitaHistorial historialFalso = new CitaHistorial();
        when(citaHistorialRepo.findById(1)).thenReturn(Optional.of(historialFalso));

        CitaHistorial resultado = citaService.buscarHistorialPorId(1);

        assertEquals(historialFalso, resultado);
        verify(citaHistorialRepo, times(1)).findById(1);
    }

    @Test
    void debeBuscarCitaPorId() {
        when(citaRepo.findById(1)).thenReturn(Optional.of(citaFalsa));

        Cita resultado = citaService.buscarCitaPorId(1);

        assertEquals(citaFalsa, resultado);
        verify(citaRepo, times(1)).findById(1);
    }

    @Test
    void debeBuscarCitasPorUsuario() {
        List<Cita> citas = List.of(citaFalsa);
        when(citaRepo.findByIdUsuario(7)).thenReturn(citas);

        List<Cita> resultado = citaService.buscarCitasPorUsuario(7);

        assertEquals(citas, resultado);
        verify(citaRepo, times(1)).findByIdUsuario(7);
    }

    @Test
    void debeBuscarHistorialPorUsuario() {
        CitaHistorial historialFalso = new CitaHistorial();
        when(citaHistorialRepo.findByCita(citaFalsa)).thenReturn(historialFalso);

        CitaHistorial resultado = citaService.buscarHistorialPorUsuario(citaFalsa);

        assertEquals(historialFalso, resultado);
        verify(citaHistorialRepo, times(1)).findByCita(citaFalsa);
    }

    @Test
    void debeModificarCita() {
        Cita citaExistente = new Cita();
        citaExistente.setId(1);
        citaExistente.setFecha(fechaPasada);

        Cita citaActualizada = new Cita();
        citaActualizada.setId(1);
        citaActualizada.setFecha(fechaFutura);

        when(citaRepo.findById(1)).thenReturn(Optional.of(citaExistente));
        when(citaRepo.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        citaService.modificarCita(citaActualizada);

        assertEquals(fechaFutura, citaExistente.getFecha());
        verify(citaRepo, times(1)).findById(1);
        verify(citaRepo, times(1)).save(citaExistente);
    }

    @Test
    void debeEliminarCitaCuandoFechaEsPasada() {
        Cita citaVencida = new Cita();
        citaVencida.setId(2);
        citaVencida.setFecha(fechaPasada);
        citaVencida.setVigencia(true);

        when(citaRepo.findById(2)).thenReturn(Optional.of(citaVencida));
        when(citaRepo.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        citaService.eliminarCita(2);

        assertFalse(citaVencida.getVigencia());
        verify(citaRepo, times(1)).save(citaVencida);
    }

    @Test
    void noDebeEliminarCitaCuandoFechaNoEsPasada() {
        when(citaRepo.findById(1)).thenReturn(Optional.of(citaFalsa));

        citaService.eliminarCita(1);

        assertTrue(citaFalsa.getVigencia());
        verify(citaRepo, never()).save(any(Cita.class));
    }
}