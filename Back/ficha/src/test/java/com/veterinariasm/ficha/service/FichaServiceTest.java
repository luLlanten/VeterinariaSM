package com.veterinariasm.ficha.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinariasm.ficha.client.UsuarioClient;
import com.veterinariasm.ficha.dto.FichaDTO;
import com.veterinariasm.ficha.dto.MascotaDTO;
import com.veterinariasm.ficha.dto.UsuarioDTO;
import com.veterinariasm.ficha.model.Ficha;
import com.veterinariasm.ficha.model.Mascota;
import com.veterinariasm.ficha.model.Necropsia;
import com.veterinariasm.ficha.repo.FichaRepo;
import com.veterinariasm.ficha.repo.MascotaRepo;
import com.veterinariasm.ficha.repo.NecropsiaRepo;

@ExtendWith(MockitoExtension.class)
class FichaServiceTest {

    @Mock
    private FichaRepo fichaRepo;

    @Mock
    private MascotaRepo mascotaRepo;

    @Mock
    private NecropsiaRepo necropsiaRepo;

    @Mock
    private UsuarioClient usuarioClient;

    @InjectMocks
    private FichaService fichaService;

    private UsuarioDTO usuarioDTOFalso;
    private Ficha fichaFalsa;
    private Mascota mascotaFalsa;
    private Necropsia necropsiaFalsa;

    @BeforeEach
    void setUp() {
        usuarioDTOFalso = new UsuarioDTO();
        usuarioDTOFalso.setId(10);

        fichaFalsa = new Ficha();
        fichaFalsa.setId(1);
        fichaFalsa.setAntecedentes("Vacunas al día");
        fichaFalsa.setIdUsuario(10);
        fichaFalsa.setIdMascota(1);

        mascotaFalsa = new Mascota();
        mascotaFalsa.setId(1);
        mascotaFalsa.setNombre("Luna");
        mascotaFalsa.setEspecie("Canino");
        mascotaFalsa.setPeso(12.5);
        mascotaFalsa.setTamanio(12.0);
        mascotaFalsa.setRaza("Mestizo");
        mascotaFalsa.setActivo(true);
        mascotaFalsa.setChip("123456789");
        mascotaFalsa.setIdUsuario(10);

        necropsiaFalsa = new Necropsia();
        necropsiaFalsa.setId(1);
        necropsiaFalsa.setCondicion_corporal_visual("Normal");
        necropsiaFalsa.setGrado_de_descomposicion("Leve");
        necropsiaFalsa.setExamen("General");
        necropsiaFalsa.setMuestra_remitidas("Tejido");
        necropsiaFalsa.setIdUsuario(10);
        necropsiaFalsa.setIdMascota(1);
    }

    @Test
    void debeCrearFichaCuandoUsuarioExiste() {
        FichaDTO dto = new FichaDTO();
        dto.setUsuarioDTO(10);
        dto.setMascotaDTO(1);
        dto.setAntecedentes("Control anual");

        when(usuarioClient.findUsuarioDTOById(10)).thenReturn(usuarioDTOFalso);
        when(fichaRepo.save(any(Ficha.class))).thenAnswer(inv -> inv.getArgument(0));

        Boolean resultado = fichaService.crearFicha(dto);

        assertTrue(resultado);
        verify(fichaRepo, times(1)).save(any(Ficha.class));
    }

    @Test
    void debeRetornarFalseEnCrearFichaCuandoOcurreExcepcion() {
        FichaDTO dto = new FichaDTO();
        dto.setUsuarioDTO(99);

        when(usuarioClient.findUsuarioDTOById(99)).thenThrow(new RuntimeException("No encontrado"));

        Boolean resultado = fichaService.crearFicha(dto);

        assertFalse(resultado);
        verify(fichaRepo, never()).save(any());
    }

    @Test
    void debeCrearMascotaConFechaIngresoYUsuarioNull() {
        MascotaDTO dto = new MascotaDTO();
        dto.setNombre("Toby");
        dto.setEspecie("Felino");
        dto.setPeso(4.2);
        dto.setTamaño(10.0);
        dto.setRaza("Siames");
        dto.setActivo(true);
        dto.setChip("987654321");

        when(mascotaRepo.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota creada = fichaService.crearMascota(dto, true);

        assertNotNull(creada);
        assertEquals("Toby", creada.getNombre());
        assertEquals(10.0, creada.getTamanio());
        assertNotNull(creada.getFecha_ingreso());
        assertNull(creada.getFecha_alta());
        assertNull(creada.getIdUsuario());
        verify(mascotaRepo, times(1)).save(any(Mascota.class));
    }

    @Test
    void debeCrearNecropsiaConFechaActual() {
        when(necropsiaRepo.save(any(Necropsia.class))).thenAnswer(inv -> inv.getArgument(0));

        Necropsia creada = fichaService.crearNecropsia(necropsiaFalsa);

        assertNotNull(creada);
        assertNotNull(creada.getFecha());
        assertEquals("General", creada.getExamen());
        verify(necropsiaRepo, times(1)).save(any(Necropsia.class));
    }

    @Test
    void debeDarAltaAMascotaSeteandoFechaAlta() {
        when(mascotaRepo.findById(1)).thenReturn(Optional.of(mascotaFalsa));
        when(mascotaRepo.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota actualizada = fichaService.darAlta(1);

        assertNotNull(actualizada.getFecha_alta());
        verify(mascotaRepo, times(1)).save(mascotaFalsa);
    }

    @Test
    void debeModificarMascotaExistente() {
        Mascota cambios = new Mascota();
        cambios.setId(1);
        cambios.setActivo(false);
        cambios.setPeso(13.0);
        cambios.setTamanio(20.0);

        when(mascotaRepo.findById(1)).thenReturn(Optional.of(mascotaFalsa));
        when(mascotaRepo.save(any(Mascota.class))).thenAnswer(inv -> inv.getArgument(0));

        Mascota modificada = fichaService.modificarMascota(cambios);

        assertFalse(modificada.getActivo());
        assertEquals(13.0, modificada.getPeso());
        assertEquals(20.0, modificada.getTamanio());
        verify(mascotaRepo, times(1)).save(mascotaFalsa);
    }

    @Test
    void debeDesactivarMascota() {
        when(mascotaRepo.findById(1)).thenReturn(Optional.of(mascotaFalsa));

        fichaService.desactivarMascota(1);

        assertFalse(mascotaFalsa.getActivo());
    }

    @Test
    void debeConsultarMascotasFichasYNecropsias() {
        List<Mascota> mascotas = List.of(mascotaFalsa);
        List<Ficha> fichas = List.of(fichaFalsa);
        List<Necropsia> necropsias = List.of(necropsiaFalsa);

        when(mascotaRepo.findByIdUsuario(10)).thenReturn(mascotas);
        when(fichaRepo.findByIdUsuario(10)).thenReturn(fichas);
        when(necropsiaRepo.findByIdMascota(1)).thenReturn(necropsiaFalsa);
        when(necropsiaRepo.findByIdUsuario(10)).thenReturn(necropsias);
        when(mascotaRepo.findById(1)).thenReturn(Optional.of(mascotaFalsa));
        when(fichaRepo.findById(1)).thenReturn(Optional.of(fichaFalsa));
        when(necropsiaRepo.findById(1)).thenReturn(Optional.of(necropsiaFalsa));
        when(mascotaRepo.findAll()).thenReturn(mascotas);
        when(fichaRepo.findAll()).thenReturn(fichas);
        when(necropsiaRepo.findAll()).thenReturn(necropsias);

        assertEquals(mascotas, fichaService.buscarMascotaPorUsuario(10));
        assertEquals(fichas, fichaService.buscarFichaPorUsuario(10));
        assertEquals(necropsiaFalsa, fichaService.buscarNecropsiaPorIdMascota(1));
        assertEquals(necropsias, fichaService.buscarNecropsiaPorIdUsuario(10));
        assertEquals(mascotaFalsa, fichaService.buscarMascotaPorId(1));
        assertEquals(fichaFalsa, fichaService.buscarFichaPorId(1));
        assertEquals(necropsiaFalsa, fichaService.buscarNecropsiaPorId(1));
        assertEquals(mascotas, fichaService.todasLasMascotas());
        assertEquals(fichas, fichaService.todasLasFichas());
        assertEquals(necropsias, fichaService.todasLasNecropsias());
    }
}