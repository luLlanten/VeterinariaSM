package com.veterinariasm.admin.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.veterinariasm.admin.dto.MedicamentoDTO;
import com.veterinariasm.admin.dto.ServicioDTO;

@FeignClient (name = "catalogo", path = "/catalogo")
public interface CatalogoClient {
    @PutMapping ("/update/med")
    MedicamentoDTO updateMedicamento(@RequestBody MedicamentoDTO medicamento);

    @PutMapping ("/update/serv")
    ServicioDTO updateServicios(@RequestBody ServicioDTO servicioDTO);

    @PostMapping ("/medicamentos")
    MedicamentoDTO createMedicamento(@RequestBody MedicamentoDTO medCreateDTO);

    @PostMapping ("/servicios")
    ServicioDTO createServicio(@RequestBody ServicioDTO servCreateDTO);

}
