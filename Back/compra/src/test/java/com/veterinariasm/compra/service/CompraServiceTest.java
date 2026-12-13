package com.veterinariasm.compra.service;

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

import com.veterinariasm.compra.client.CatalogoClient;
import com.veterinariasm.compra.client.UsuarioClient;
import com.veterinariasm.compra.dto.MedicamentoDTO;
import com.veterinariasm.compra.dto.ServicioDTO;
import com.veterinariasm.compra.model.Boleta;
import com.veterinariasm.compra.model.Carrito;
import com.veterinariasm.compra.model.MedCarrito;
import com.veterinariasm.compra.model.SerCarrito;
import com.veterinariasm.compra.repo.BoletaRepo;
import com.veterinariasm.compra.repo.CarritoRepo;
import com.veterinariasm.compra.repo.MedCarritoRepo;
import com.veterinariasm.compra.repo.SerCarritoRepo;

@ExtendWith(MockitoExtension.class)
class CompraServiceTest {

    @Mock
    private BoletaRepo boletaRepo;

    @Mock
    private CarritoRepo carritoRepo;

    @Mock
    private MedCarritoRepo medCarritoRepo;

    @Mock
    private SerCarritoRepo serCarritoRepo;

    @Mock
    private CatalogoClient catalogoClient;

    @Mock
    private UsuarioClient usuarioClient;

    @InjectMocks
    private CompraService compraService;

    private Carrito carritoFalso;
    private ServicioDTO servicioDTOFalso;
    private MedicamentoDTO medicamentoDTOFalso;
    private Boleta boletaFalsa;

    @BeforeEach
    void setUp() {
        carritoFalso = new Carrito();
        carritoFalso.setId(1);
        carritoFalso.setCantidad(2);
        carritoFalso.setTotal(15000.0);
        carritoFalso.setUsuarioId(10);

        servicioDTOFalso = new ServicioDTO();
        servicioDTOFalso.setId(1);
        servicioDTOFalso.setPrecio(8000.0);

        medicamentoDTOFalso = new MedicamentoDTO();
        medicamentoDTOFalso.setId(5);
        medicamentoDTOFalso.setPrecio(7000.0);

        boletaFalsa = new Boleta();
        boletaFalsa.setId(1);
        boletaFalsa.setCarrito(carritoFalso);
    }

    @Test
    void debeCrearCarritoConCantidadCeroYUsuarioNull() {
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        Carrito creado = compraService.crearCarrito();

        assertNotNull(creado);
        assertEquals(0, creado.getCantidad());
        assertNull(creado.getUsuarioId());
        verify(carritoRepo, times(1)).save(any(Carrito.class));
    }

    @Test
    void debeVaciarCarritoManteniendoUsuarioId() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        compraService.vaciarCarrito(1);

        assertEquals(0, carritoFalso.getCantidad());
        assertEquals(0.0, carritoFalso.getTotal());
        assertEquals(10, carritoFalso.getUsuarioId());
        verify(carritoRepo, times(1)).save(carritoFalso);
    }

    @Test
    void debeAniadirServicioYActualizarCantidadYTotal() {
        carritoFalso.setCantidad(0);
        carritoFalso.setTotal(0.0);
        when(catalogoClient.getServiciosById(1)).thenReturn(servicioDTOFalso);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(serCarritoRepo.save(any(SerCarrito.class))).thenAnswer(inv -> inv.getArgument(0));
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        compraService.aniadirServicio(1, 1);

        assertEquals(1, carritoFalso.getCantidad());
        assertEquals(8000.0, carritoFalso.getTotal());
        verify(serCarritoRepo, times(1)).save(any(SerCarrito.class));
        verify(carritoRepo, times(1)).save(carritoFalso);
    }

    @Test
    void debeListarServiciosElegidos() {
        SerCarrito item = new SerCarrito(servicioDTOFalso, carritoFalso);
        List<SerCarrito> lista = List.of(item);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(lista);

        List<SerCarrito> resultado = compraService.verServiciosElegidos(1);

        assertEquals(1, resultado.size());
        assertEquals(lista, resultado);
    }

    @Test
    void debeEliminarServicioDelCarrito() {
        when(catalogoClient.getServiciosById(1)).thenReturn(servicioDTOFalso);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));

        compraService.eliminarServicio(1, 1);

        verify(serCarritoRepo, times(1)).delete(any(SerCarrito.class));
    }

    @Test
    void debeAniadirMedicamentoYActualizarCantidadYTotal() {
        carritoFalso.setCantidad(0);
        carritoFalso.setTotal(0.0);
        when(catalogoClient.getMedicamentoById(5)).thenReturn(medicamentoDTOFalso);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.save(any(MedCarrito.class))).thenAnswer(inv -> inv.getArgument(0));
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        compraService.aniadirMedicamento(5, 1);

        assertEquals(1, carritoFalso.getCantidad());
        assertEquals(7000.0, carritoFalso.getTotal());
        verify(medCarritoRepo, times(1)).save(any(MedCarrito.class));
        verify(carritoRepo, times(1)).save(carritoFalso);
    }

    @Test
    void debeListarMedicamentosElegidos() {
        MedCarrito item = new MedCarrito(medicamentoDTOFalso, carritoFalso);
        List<MedCarrito> lista = List.of(item);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(lista);

        List<MedCarrito> resultado = compraService.verMedicamentosElegidos(1);

        assertEquals(1, resultado.size());
        assertEquals(lista, resultado);
    }

    @Test
    void debeEliminarMedicamentoDelCarrito() {
        when(catalogoClient.getMedicamentoById(5)).thenReturn(medicamentoDTOFalso);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));

        compraService.eliminarMedicamento(5, 1);

        verify(medCarritoRepo, times(1)).delete(any(MedCarrito.class));
    }

    @Test
    void debeRealizarCompraGuardarBoletaYActualizarStockDeMedicamentos() {
        SerCarrito serItem = new SerCarrito(servicioDTOFalso, carritoFalso);
        MedCarrito medItem = new MedCarrito(medicamentoDTOFalso, carritoFalso);

        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(serItem));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem));

        assertDoesNotThrow(() -> compraService.comprar(carritoFalso));

        verify(boletaRepo, times(1)).save(any(Boleta.class));
        verify(catalogoClient, times(1)).stockMedicamento(5);
    }

    @Test
    void debeContinuarEnComprarSiFallaStockMedicamento() {
        MedCarrito medItem = new MedCarrito(medicamentoDTOFalso, carritoFalso);

        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of());
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem));
        doThrow(new RuntimeException("Error de stock")).when(catalogoClient).stockMedicamento(5);

        assertDoesNotThrow(() -> compraService.comprar(carritoFalso));

        verify(boletaRepo, times(1)).save(any(Boleta.class));
        verify(catalogoClient, times(1)).stockMedicamento(5);
    }

    @Test
    void debeConsultarBoletasYCarritosParaAdmin() {
        List<Boleta> boletas = List.of(boletaFalsa);
        List<Carrito> carritos = List.of(carritoFalso);

        when(boletaRepo.findAll()).thenReturn(boletas);
        when(boletaRepo.findById(1)).thenReturn(Optional.of(boletaFalsa));
        when(boletaRepo.findByCarrito(carritoFalso)).thenReturn(boletas);
        when(carritoRepo.findAll()).thenReturn(carritos);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(carritoRepo.findByUsuarioId(10)).thenReturn(carritoFalso);

        assertEquals(boletas, compraService.todasLasBoletas());
        assertEquals(boletaFalsa, compraService.buscarBoleta(1));
        assertEquals(boletas, compraService.buscarBoletasPorCarrito(carritoFalso));
        assertEquals(carritos, compraService.todosLosCarritos());
        assertEquals(carritoFalso, compraService.buscarCarritoPorId(1));
        assertEquals(carritoFalso, compraService.buscarCarritoPorUsuario(10));
    }
}