package com.veterinariasm.ficha.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.veterinariasm.ficha.dto.FichaCompletaDTO;
import com.veterinariasm.ficha.dto.FichaDTO;
import com.veterinariasm.ficha.dto.MascotaDTO;
import com.veterinariasm.ficha.model.Ficha;
import com.veterinariasm.ficha.model.Mascota;
import com.veterinariasm.ficha.model.Necropsia;
import com.veterinariasm.ficha.service.FichaService;

@ExtendWith(MockitoExtension.class)
class FichaControllerTest {

    @Mock
    private FichaService fichaService;

    @InjectMocks
    private FichaController controller;

    private Ficha fichaFalsa;
    private Mascota mascotaFalsa;
    private Necropsia necropsiaFalsa;

    @BeforeEach
    void setUp() {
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

    private FichaCompletaDTO fichaCompletaDTO() {
        FichaDTO ficha = new FichaDTO();
        ficha.setUsuarioDTO(10);
        ficha.setAntecedentes("Control anual");

        FichaCompletaDTO dto = new FichaCompletaDTO();
        dto.setFicha(ficha);
        dto.setMascota(new MascotaDTO());
        return dto;
    }

    @Test
    void debeCrearMascotaYFichaCorrectamente() {
        FichaCompletaDTO dto = fichaCompletaDTO();

        when(fichaService.usuarioExiste(10)).thenReturn(true);
        when(fichaService.crearMascota(dto.getMascota(), 10)).thenReturn(mascotaFalsa);
        when(fichaService.crearFicha(dto.getFicha(), 1)).thenReturn(fichaFalsa);

        ResponseEntity<Mascota> response = controller.crearFichaMascota(dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mascotaFalsa, response.getBody());
        verify(fichaService, times(1)).crearFicha(dto.getFicha(), 1);
    }

    @Test
    void debeRetornarNotFoundYNoCrearNadaSiElUsuarioNoExiste() {
        FichaCompletaDTO dto = fichaCompletaDTO();
        when(fichaService.usuarioExiste(10)).thenReturn(false);

        ResponseEntity<Mascota> response = controller.crearFichaMascota(dto);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(fichaService, never()).crearMascota(any(), any());
        verify(fichaService, never()).crearFicha(any(), any());
    }

    @Test
    void debeRetornarBadRequestSiCrearFichaMascotaFalla() {
        FichaCompletaDTO dto = fichaCompletaDTO();
        when(fichaService.usuarioExiste(10)).thenThrow(new RuntimeException("Error"));

        ResponseEntity<Mascota> response = controller.crearFichaMascota(dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void debeRetornarBadRequestSiLaSolicitudNoTraeLosDatosDeLaFicha() {
        ResponseEntity<Mascota> response = controller.crearFichaMascota(new FichaCompletaDTO());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void debeCrearNecropsiaCorrectamente() {
        when(fichaService.crearNecropsia(necropsiaFalsa)).thenReturn(necropsiaFalsa);

        ResponseEntity<Necropsia> response = controller.crearNecropsia(necropsiaFalsa);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(necropsiaFalsa, response.getBody());
    }

    @Test
    void debeRetornarBadRequestSiCrearNecropsiaFalla() {
        when(fichaService.crearNecropsia(necropsiaFalsa)).thenThrow(new RuntimeException());

        ResponseEntity<Necropsia> response = controller.crearNecropsia(necropsiaFalsa);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void debeDarAltaAMascota() {
        when(fichaService.darAlta(1)).thenReturn(mascotaFalsa);

        ResponseEntity<Mascota> response = controller.darAlta(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mascotaFalsa, response.getBody());
    }

    @Test
    void debeRetornarBadRequestSiDarAltaFalla() {
        when(fichaService.darAlta(99)).thenThrow(new RuntimeException());

        ResponseEntity<Mascota> response = controller.darAlta(99);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void debeBuscarMascotasFichasYNecropsiasPorUsuarioOMascota() {
        List<Mascota> mascotas = List.of(mascotaFalsa);
        List<Ficha> fichas = List.of(fichaFalsa);
        List<Necropsia> necropsias = List.of(necropsiaFalsa);

        when(fichaService.buscarMascotaPorUsuario(10)).thenReturn(mascotas);
        ResponseEntity<List<Mascota>> respMascotas = controller.buscarMascotaPorUser(10);
        assertEquals(HttpStatus.OK, respMascotas.getStatusCode());
        assertEquals(mascotas, respMascotas.getBody());

        when(fichaService.buscarFichaPorUsuario(10)).thenReturn(fichas);
        ResponseEntity<List<Ficha>> respFichas = controller.buscarFichaPorIdUser(10);
        assertEquals(HttpStatus.OK, respFichas.getStatusCode());
        assertEquals(fichas, respFichas.getBody());

        when(fichaService.buscarNecropsiaPorIdMascota(1)).thenReturn(necropsiaFalsa);
        ResponseEntity<Necropsia> respNecMasc = controller.buscarNecropsiaPorIdMascota(1);
        assertEquals(HttpStatus.OK, respNecMasc.getStatusCode());
        assertEquals(necropsiaFalsa, respNecMasc.getBody());

        when(fichaService.buscarNecropsiaPorIdUsuario(10)).thenReturn(necropsias);
        ResponseEntity<List<Necropsia>> respNecUser = controller.buscarNecropsiaPorIdUsuario(10);
        assertEquals(HttpStatus.OK, respNecUser.getStatusCode());
        assertEquals(necropsias, respNecUser.getBody());
    }

    @Test
    void debeRetornarBadRequestEnBusquedasCuandoFallaServicio() {
        when(fichaService.buscarMascotaPorUsuario(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.BAD_REQUEST, controller.buscarMascotaPorUser(10).getStatusCode());

        when(fichaService.buscarFichaPorUsuario(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.BAD_REQUEST, controller.buscarFichaPorIdUser(10).getStatusCode());

        when(fichaService.buscarNecropsiaPorIdMascota(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.BAD_REQUEST, controller.buscarNecropsiaPorIdMascota(1).getStatusCode());

        when(fichaService.buscarNecropsiaPorIdUsuario(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.BAD_REQUEST, controller.buscarNecropsiaPorIdUsuario(10).getStatusCode());
    }

    @Test
    void debeModificarYDesactivarMascota() {
        when(fichaService.modificarMascota(mascotaFalsa)).thenReturn(mascotaFalsa);
        ResponseEntity<Mascota> modResp = controller.modificarMascota(mascotaFalsa);
        assertEquals(HttpStatus.ACCEPTED, modResp.getStatusCode());

        doNothing().when(fichaService).desactivarMascota(1);
        ResponseEntity<Void> delResp = controller.desactivarMascota(1);
        assertEquals(HttpStatus.NO_CONTENT, delResp.getStatusCode());
    }

    @Test
    void debeRetornarNotFoundAlModificarODesactivarSiFalla() {
        when(fichaService.modificarMascota(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.NOT_FOUND, controller.modificarMascota(mascotaFalsa).getStatusCode());

        doThrow(new RuntimeException()).when(fichaService).desactivarMascota(99);
        assertEquals(HttpStatus.NOT_FOUND, controller.desactivarMascota(99).getStatusCode());
    }

    @Test
    void debeObtenerYListarFichasMascotasYNecropsias() {
        List<Ficha> fichas = List.of(fichaFalsa);
        List<Mascota> mascotas = List.of(mascotaFalsa);
        List<Necropsia> necropsias = List.of(necropsiaFalsa);

        when(fichaService.buscarFichaPorId(1)).thenReturn(fichaFalsa);
        assertEquals(HttpStatus.OK, controller.getFichaById(1).getStatusCode());

        when(fichaService.todasLasFichas()).thenReturn(fichas);
        assertEquals(HttpStatus.OK, controller.getAllFicha().getStatusCode());

        when(fichaService.buscarMascotaPorId(1)).thenReturn(mascotaFalsa);
        assertEquals(HttpStatus.OK, controller.getMascotaPorId(1).getStatusCode());

        when(fichaService.todasLasMascotas()).thenReturn(mascotas);
        assertEquals(HttpStatus.OK, controller.getAllMascota().getStatusCode());

        when(fichaService.buscarNecropsiaPorId(1)).thenReturn(necropsiaFalsa);
        assertEquals(HttpStatus.OK, controller.getNecropsiaPorId(1).getStatusCode());

        when(fichaService.todasLasNecropsias()).thenReturn(necropsias);
        assertEquals(HttpStatus.OK, controller.getAllNecropsia().getStatusCode());
    }

    @Test
    void debeRetornarNoContentEnListadosVaciosYBadRequestSiBuscarPorIdFalla() {
        when(fichaService.todasLasFichas()).thenReturn(List.of());
        assertEquals(HttpStatus.NO_CONTENT, controller.getAllFicha().getStatusCode());

        when(fichaService.todasLasMascotas()).thenReturn(List.of());
        assertEquals(HttpStatus.NO_CONTENT, controller.getAllMascota().getStatusCode());

        when(fichaService.todasLasNecropsias()).thenReturn(List.of());
        assertEquals(HttpStatus.NO_CONTENT, controller.getAllNecropsia().getStatusCode());

        when(fichaService.buscarFichaPorId(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.BAD_REQUEST, controller.getFichaById(99).getStatusCode());

        when(fichaService.buscarMascotaPorId(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.BAD_REQUEST, controller.getMascotaPorId(99).getStatusCode());

        when(fichaService.buscarNecropsiaPorId(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.BAD_REQUEST, controller.getNecropsiaPorId(99).getStatusCode());
    }
}