package com.veterinariasm.compra.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.veterinariasm.compra.client.CatalogoClient;
import com.veterinariasm.compra.dto.MedicamentoDTO;
import com.veterinariasm.compra.dto.MedicamentoStockDTO;
import com.veterinariasm.compra.dto.ProdCarritoDTO;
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

    // las filas del carrito ahora tienen id propia: id, servicio/medicamento, carrito
    private SerCarrito serItem() {
        return new SerCarrito(1, servicioDTOFalso, carritoFalso);
    }

    private MedCarrito medItem(Integer id) {
        return new MedCarrito(id, medicamentoDTOFalso, carritoFalso);
    }

    @Test
    void debeCrearCarritoVacioConTotalCeroYSinUsuario() {
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        Carrito creado = compraService.crearCarrito();

        assertNotNull(creado);
        assertEquals(0, creado.getCantidad());
        assertEquals(0.0, creado.getTotal());
        assertNull(creado.getUsuarioId());
        verify(carritoRepo, times(1)).save(any(Carrito.class));
    }

    @Test
    void debeVaciarCarritoBorrandoSusFilasYManteniendoUsuarioId() {
        SerCarrito ser = serItem();
        MedCarrito med = medItem(1);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(ser));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(med));
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        compraService.vaciarCarrito(1);

        assertEquals(0, carritoFalso.getCantidad());
        assertEquals(0.0, carritoFalso.getTotal());
        assertEquals(10, carritoFalso.getUsuarioId());
        verify(serCarritoRepo, times(1)).deleteAll(List.of(ser));
        verify(medCarritoRepo, times(1)).deleteAll(List.of(med));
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
    void debeAniadirServicioCuandoElTotalDelCarritoEsNulo() {
        carritoFalso.setCantidad(0);
        carritoFalso.setTotal(null);
        when(catalogoClient.getServiciosById(1)).thenReturn(servicioDTOFalso);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        compraService.aniadirServicio(1, 1);

        assertEquals(1, carritoFalso.getCantidad());
        assertEquals(8000.0, carritoFalso.getTotal());
    }

    @Test
    void debeListarServiciosElegidos() {
        List<SerCarrito> lista = List.of(serItem());
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(lista);

        List<SerCarrito> resultado = compraService.verServiciosElegidos(1);

        assertEquals(1, resultado.size());
        assertEquals(lista, resultado);
    }

    @Test
    void debeEliminarUnServicioDelCarritoYDescontarSuPrecio() {
        SerCarrito item = serItem();
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(item));
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        compraService.eliminarServicio(1, 1);

        verify(serCarritoRepo, times(1)).delete(item);
        assertEquals(1, carritoFalso.getCantidad());
        assertEquals(7000.0, carritoFalso.getTotal());
        verify(carritoRepo, times(1)).save(carritoFalso);
    }

    @Test
    void noDebeCambiarNadaAlEliminarUnServicioQueNoEstaEnElCarrito() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of());

        compraService.eliminarServicio(1, 1);

        verify(serCarritoRepo, never()).delete(any(SerCarrito.class));
        verify(carritoRepo, never()).save(any(Carrito.class));
        assertEquals(2, carritoFalso.getCantidad());
        assertEquals(15000.0, carritoFalso.getTotal());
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
        List<MedCarrito> lista = List.of(medItem(1));
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(lista);

        List<MedCarrito> resultado = compraService.verMedicamentosElegidos(1);

        assertEquals(1, resultado.size());
        assertEquals(lista, resultado);
    }

    @Test
    void debeEliminarUnMedicamentoDelCarritoYDescontarSuPrecio() {
        MedCarrito item = medItem(1);
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(item));
        when(carritoRepo.save(any(Carrito.class))).thenAnswer(inv -> inv.getArgument(0));

        compraService.eliminarMedicamento(5, 1);

        verify(medCarritoRepo, times(1)).delete(item);
        assertEquals(1, carritoFalso.getCantidad());
        assertEquals(8000.0, carritoFalso.getTotal());
        verify(carritoRepo, times(1)).save(carritoFalso);
    }

    @Test
    void noDebeCambiarNadaAlEliminarUnMedicamentoQueNoEstaEnElCarrito() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem(1)));

        compraService.eliminarMedicamento(99, 1);

        verify(medCarritoRepo, never()).delete(any(MedCarrito.class));
        verify(carritoRepo, never()).save(any(Carrito.class));
        assertEquals(2, carritoFalso.getCantidad());
    }

    @Test
    void debeRealizarCompraGuardarBoletaConTotalYDescontarStock() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(serCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(serItem()));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem(1)));
        when(catalogoClient.getStockMedicamento(5)).thenReturn(new MedicamentoStockDTO(5, "Carprofen", 10));
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        List<ProdCarritoDTO> productos = compraService.comprar(carritoFalso);

        assertEquals(2, productos.size());
        assertNotNull(productos.get(0).getServicio());
        assertNotNull(productos.get(1).getMedicamento());
        verify(catalogoClient, times(1)).stockMedicamento(5);

        ArgumentCaptor<Boleta> captor = ArgumentCaptor.forClass(Boleta.class);
        verify(boletaRepo, times(1)).save(captor.capture());
        assertEquals(15000.0, captor.getValue().getTotal());
        assertEquals(2, captor.getValue().getCantidad());
        assertEquals(carritoFalso, captor.getValue().getCarrito());
        assertNotNull(captor.getValue().getFecha());
    }

    @Test
    void debeDescontarElStockUnaVezPorCadaUnidadComprada() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem(1), medItem(2)));
        when(catalogoClient.getStockMedicamento(5)).thenReturn(new MedicamentoStockDTO(5, "Carprofen", 5));
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        List<ProdCarritoDTO> productos = compraService.comprar(carritoFalso);

        assertEquals(2, productos.size());
        verify(catalogoClient, times(2)).stockMedicamento(5);
    }

    @Test
    void noDebeComprarSiElCarritoEstaVacio() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> compraService.comprar(carritoFalso));

        assertEquals("El carrito esta vacio", error.getMessage());
        verify(boletaRepo, never()).save(any(Boleta.class));
        verify(catalogoClient, never()).stockMedicamento(any());
    }

    @Test
    void noDebeComprarSiNoAlcanzaElStockYNoDebeGuardarBoletaNiDescontar() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem(1)));
        when(catalogoClient.getStockMedicamento(5)).thenReturn(new MedicamentoStockDTO(5, "Carprofen", 0));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> compraService.comprar(carritoFalso));

        assertTrue(error.getMessage().contains("Stock insuficiente"));
        assertTrue(error.getMessage().contains("Carprofen"));
        verify(catalogoClient, never()).stockMedicamento(any());
        verify(boletaRepo, never()).save(any(Boleta.class));
    }

    @Test
    void noDebeComprarSiSePidenMasUnidadesQueElStockDisponible() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem(1), medItem(2)));
        when(catalogoClient.getStockMedicamento(5)).thenReturn(new MedicamentoStockDTO(5, "Carprofen", 1));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> compraService.comprar(carritoFalso));

        assertTrue(error.getMessage().contains("quedan 1 y se pidieron 2"));
        verify(boletaRepo, never()).save(any(Boleta.class));
    }

    @Test
    void noDebeGuardarLaBoletaSiFallaElDescuentoDeStock() {
        when(carritoRepo.findById(1)).thenReturn(Optional.of(carritoFalso));
        when(medCarritoRepo.findByCarrito(carritoFalso)).thenReturn(List.of(medItem(1)));
        when(catalogoClient.getStockMedicamento(5)).thenReturn(new MedicamentoStockDTO(5, "Carprofen", 3));
        doThrow(new RuntimeException("Error de stock")).when(catalogoClient).stockMedicamento(5);

        assertThrows(RuntimeException.class, () -> compraService.comprar(carritoFalso));

        verify(boletaRepo, never()).save(any(Boleta.class));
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
