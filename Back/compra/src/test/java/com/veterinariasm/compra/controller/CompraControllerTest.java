package com.veterinariasm.compra.controller;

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

import com.veterinariasm.compra.dto.ProdCarritoDTO;
import com.veterinariasm.compra.model.Boleta;
import com.veterinariasm.compra.model.Carrito;
import com.veterinariasm.compra.model.MedCarrito;
import com.veterinariasm.compra.model.SerCarrito;
import com.veterinariasm.compra.service.CompraService;

@ExtendWith(MockitoExtension.class)
class CompraControllerTest {

    @Mock
    private CompraService service;

    @InjectMocks
    private CompraController controller;

    private Carrito carritoFalso;
    private Boleta boletaFalsa;

    @BeforeEach
    void setUp() {
        carritoFalso = new Carrito();
        carritoFalso.setId(1);
        carritoFalso.setCantidad(2);
        carritoFalso.setTotal(15000.0);
        carritoFalso.setUsuarioId(10);

        boletaFalsa = new Boleta();
        boletaFalsa.setId(1);
        boletaFalsa.setCarrito(carritoFalso);
    }

    @Test
    void debeCrearCarritoYDevolverloEnLaRespuesta() {
        when(service.crearCarrito()).thenReturn(carritoFalso);

        ResponseEntity<Carrito> response = controller.crearCarrito();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(carritoFalso, response.getBody());
        verify(service, times(1)).crearCarrito();
    }

    @Test
    void debeRetornarBadRequestSiCrearCarritoFalla() {
        doThrow(new RuntimeException("Error al crear")).when(service).crearCarrito();

        ResponseEntity<Carrito> response = controller.crearCarrito();

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void debeComprarYVaciarCarrito() {
        when(service.comprar(carritoFalso)).thenReturn(List.<ProdCarritoDTO>of());
        doNothing().when(service).vaciarCarrito(1);

        ResponseEntity<String> response = controller.comprar(carritoFalso);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).comprar(carritoFalso);
        verify(service, times(1)).vaciarCarrito(1);
    }

    @Test
    void debeRetornarBadRequestConElMotivoSiComprarFalla() {
        when(service.comprar(carritoFalso)).thenThrow(new IllegalStateException("Stock insuficiente de Carprofen: quedan 1 y se pidieron 2"));

        ResponseEntity<String> response = controller.comprar(carritoFalso);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Stock insuficiente de Carprofen: quedan 1 y se pidieron 2", response.getBody());
        // si la compra falla no se debe vaciar el carrito
        verify(service, never()).vaciarCarrito(any());
    }

    @Test
    void debeAgregarServicioYRetornarAccepted() {
        doNothing().when(service).aniadirServicio(2, 1);

        ResponseEntity<Void> response = controller.agregarServicio(1, 2);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        verify(service, times(1)).aniadirServicio(2, 1);
    }

    @Test
    void debeRetornarNotFoundSiAgregarServicioFalla() {
        doThrow(new RuntimeException()).when(service).aniadirServicio(2, 1);

        ResponseEntity<Void> response = controller.agregarServicio(1, 2);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void debeVerServiciosDelCarrito() {
        List<SerCarrito> lista = List.of(new SerCarrito());
        when(service.verServiciosElegidos(1)).thenReturn(lista);

        ResponseEntity<List<SerCarrito>> response = controller.verServicios(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(lista, response.getBody());
    }

    @Test
    void debeRetornarNotFoundSiVerServiciosFalla() {
        when(service.verServiciosElegidos(99)).thenThrow(new RuntimeException());

        ResponseEntity<List<SerCarrito>> response = controller.verServicios(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void debeVerMedicamentosDelCarrito() {
        List<MedCarrito> lista = List.of(new MedCarrito());
        when(service.verMedicamentosElegidos(1)).thenReturn(lista);

        ResponseEntity<List<MedCarrito>> response = controller.verMedicamentos(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(lista, response.getBody());
    }

    @Test
    void debeRetornarNotFoundSiVerMedicamentosFalla() {
        when(service.verMedicamentosElegidos(99)).thenThrow(new RuntimeException());

        ResponseEntity<List<MedCarrito>> response = controller.verMedicamentos(99);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void debeAgregarMedicamentoYRetornarAccepted() {
        doNothing().when(service).aniadirMedicamento(5, 1);

        ResponseEntity<Void> response = controller.agregarMedicamento(1, 5);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        verify(service, times(1)).aniadirMedicamento(5, 1);
    }

    @Test
    void debeRetornarNotFoundSiAgregarMedicamentoFalla() {
        doThrow(new RuntimeException()).when(service).aniadirMedicamento(5, 1);

        ResponseEntity<Void> response = controller.agregarMedicamento(1, 5);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void debeEliminarServicioYRetornarNoContent() {
        doNothing().when(service).eliminarServicio(2, 1);

        ResponseEntity<Void> response = controller.eliminarServicio(1, 2);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service, times(1)).eliminarServicio(2, 1);
    }

    @Test
    void debeRetornarNotFoundSiEliminarServicioFalla() {
        doThrow(new RuntimeException()).when(service).eliminarServicio(2, 1);

        ResponseEntity<Void> response = controller.eliminarServicio(1, 2);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void debeEliminarMedicamentoYRetornarNoContent() {
        doNothing().when(service).eliminarMedicamento(5, 1);

        ResponseEntity<Void> response = controller.eliminarMedicamento(1, 5);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service, times(1)).eliminarMedicamento(5, 1);
    }

    @Test
    void debeRetornarNotFoundSiEliminarMedicamentoFalla() {
        doThrow(new RuntimeException()).when(service).eliminarMedicamento(5, 1);

        ResponseEntity<Void> response = controller.eliminarMedicamento(1, 5);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void debeListarBoletasYCarritosParaAdmin() {
        List<Boleta> boletas = List.of(boletaFalsa);
        List<Carrito> carritos = List.of(carritoFalso);

        when(service.todasLasBoletas()).thenReturn(boletas);
        ResponseEntity<List<Boleta>> respBoletas = controller.getAllBoletas();
        assertEquals(HttpStatus.OK, respBoletas.getStatusCode());
        assertEquals(boletas, respBoletas.getBody());

        when(service.todosLosCarritos()).thenReturn(carritos);
        ResponseEntity<List<Carrito>> respCarritos = controller.getAllCarritos();
        assertEquals(HttpStatus.OK, respCarritos.getStatusCode());
        assertEquals(carritos, respCarritos.getBody());
    }

    @Test
    void debeRetornarNoContentSiListarBoletasOCarritosFalla() {
        when(service.todasLasBoletas()).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.NO_CONTENT, controller.getAllBoletas().getStatusCode());

        when(service.todosLosCarritos()).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.NO_CONTENT, controller.getAllCarritos().getStatusCode());
    }

    @Test
    void debeObtenerBoletaPorIdYPorCarrito() {
        when(service.buscarBoleta(1)).thenReturn(boletaFalsa);
        ResponseEntity<Boleta> respBoleta = controller.getBoleta(1);
        assertEquals(HttpStatus.OK, respBoleta.getStatusCode());
        assertEquals(boletaFalsa, respBoleta.getBody());

        List<Boleta> lista = List.of(boletaFalsa);
        when(service.buscarBoletasPorCarrito(carritoFalso)).thenReturn(lista);
        ResponseEntity<List<Boleta>> respLista = controller.getBoletasByCarrito(carritoFalso);
        assertEquals(HttpStatus.OK, respLista.getStatusCode());
        assertEquals(lista, respLista.getBody());
    }

    @Test
    void debeObtenerCarritoPorIdYPorUsuario() {
        when(service.buscarCarritoPorId(1)).thenReturn(carritoFalso);
        ResponseEntity<Carrito> respId = controller.getCarritoById(1);
        assertEquals(HttpStatus.OK, respId.getStatusCode());
        assertEquals(carritoFalso, respId.getBody());

        when(service.buscarCarritoPorUsuario(10)).thenReturn(carritoFalso);
        ResponseEntity<Carrito> respUser = controller.getCarritoByUser(10);
        assertEquals(HttpStatus.OK, respUser.getStatusCode());
        assertEquals(carritoFalso, respUser.getBody());
    }

    @Test
    void debeRetornarNotFoundSiBuscarBoletaOCarritoPorIdOUserFalla() {
        when(service.buscarBoleta(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.NOT_FOUND, controller.getBoleta(99).getStatusCode());

        when(service.buscarCarritoPorId(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.NOT_FOUND, controller.getCarritoById(99).getStatusCode());

        when(service.buscarCarritoPorUsuario(any())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.NOT_FOUND, controller.getCarritoByUser(99).getStatusCode());
    }
}