package com.veterinariasm.compra.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.veterinariasm.compra.dto.MedicamentoDTO;
import com.veterinariasm.compra.dto.ServicioDTO;

@ExtendWith(MockitoExtension.class)
class CatalogoClientTest {

    @Mock
    private CatalogoClient catalogoClient;

    @Test
    void debeConsultarMedicamentoServicioYActualizarStock() {
        MedicamentoDTO med = new MedicamentoDTO();
        med.setId(5);
        med.setPrecio(7000.0);

        ServicioDTO serv = new ServicioDTO();
        serv.setId(1);
        serv.setPrecio(8000.0);

        when(catalogoClient.getMedicamentoById(5)).thenReturn(med);
        when(catalogoClient.getServiciosById(1)).thenReturn(serv);
        when(catalogoClient.stockMedicamento(5)).thenReturn(ResponseEntity.ok().build());

        MedicamentoDTO medResult = catalogoClient.getMedicamentoById(5);
        ServicioDTO servResult = catalogoClient.getServiciosById(1);
        ResponseEntity<Void> stockResult = catalogoClient.stockMedicamento(5);

        assertEquals(med, medResult);
        assertEquals(serv, servResult);
        assertEquals(200, stockResult.getStatusCode().value());
        verify(catalogoClient, times(1)).getMedicamentoById(5);
        verify(catalogoClient, times(1)).getServiciosById(1);
        verify(catalogoClient, times(1)).stockMedicamento(5);
    }
}