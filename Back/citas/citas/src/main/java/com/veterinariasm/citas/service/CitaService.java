package com.veterinariasm.citas.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.veterinariasm.citas.client.ServicioClient;
import com.veterinariasm.citas.client.UsuarioClient;
import com.veterinariasm.citas.dto.CitaDetalleDTO;
import com.veterinariasm.citas.dto.ServicioDTO;
import com.veterinariasm.citas.dto.ServicioRegistroDTO;
import com.veterinariasm.citas.dto.UsuarioDTO;
import com.veterinariasm.citas.model.Cita;
import com.veterinariasm.citas.model.CitaHistorial;
import com.veterinariasm.citas.model.CitaServicio;
import com.veterinariasm.citas.repo.CitaHistorialRepo;
import com.veterinariasm.citas.repo.CitaRepo;
import com.veterinariasm.citas.repo.CitaServicioRepo;

import io.swagger.v3.oas.annotations.media.Schema;

@Service 
public class CitaService {

    @Autowired 
    private CitaRepo citaRepo;

    @Autowired 
    private CitaServicioRepo citaServicioRepo;

    @Autowired 
    private CitaHistorialRepo citaHistorialRepo;

    @Autowired
    private UsuarioClient usuarioClient;

    @Autowired
    private ServicioClient servicioClient;


//=====================================================================================================

    @Schema (description = "metodo que crea la cita y obtiene el tipo de servicio")
    public Cita crearCitaServicio(ServicioRegistroDTO servicioDTO){
        Cita cita = new Cita();
        cita.setVigencia(true);
        cita.setFecha(servicioDTO.getFecha());
        cita.setIdUsuario(servicioDTO.getUsuario().getId());
        //primero se guarda la cita para que tenga id y despues se enlaza con el servicio
        cita = citaRepo.save(cita);

        CitaServicio citaServicio = new CitaServicio();
        citaServicio.setServicioId(servicioDTO.getServicio().getId());
        citaServicio.setCita(cita);
        citaServicioRepo.save(citaServicio);
        return cita;
    }

    @Schema (description = "metodo que entrega las citas de un usuario junto con el id del servicio pedido")
    public List<CitaDetalleDTO> buscarDetallePorUsuario(Integer idUsuario){
        List<CitaDetalleDTO> detalle = new ArrayList<>();
        for (Cita cita : citaRepo.findByIdUsuario(idUsuario)){
            CitaServicio citaServicio = citaServicioRepo.findByCita(cita);
            detalle.add(new CitaDetalleDTO(
                cita.getId(),
                cita.getFecha(),
                cita.getVigencia(),
                citaServicio == null ? null : citaServicio.getServicioId()
            ));
        }
        return detalle;
    }

    @Schema (description = "metodo que conecta el usuario con el servicio")
    public ServicioRegistroDTO linkear(Integer idUser, Integer idServicio){
        UsuarioDTO user = usuarioClient.findUsuarioDTOById(idUser);
        ServicioDTO servicio = servicioClient.findServicioDTOById(idServicio);

        ServicioRegistroDTO servicioRegistro = new ServicioRegistroDTO();
        servicioRegistro.setServicio(servicio);
        servicioRegistro.setUsuario(user);
        return servicioRegistro;
    }

    @Schema (description = "metodo que registra la fecha")
    public ServicioRegistroDTO registrarFecha(Date fecha,ServicioRegistroDTO servicioRegistroDTO){
        servicioRegistroDTO.setFecha(fecha);
        return servicioRegistroDTO;
    }
//=====================================================================================================

    @Schema (description = "metodo para guardar el historial")
    public CitaHistorial guardarHistorial(Cita cita){
        CitaHistorial historial = new CitaHistorial();
        historial.setFecha_registro(new Date()); 
        historial.setFecha_cita(cita.getFecha()); 
        historial.setRealizada(false); //para veterinario
        
        citaHistorialRepo.save(historial);
        return historial;
    }

    @Schema (description = "metodo para buscar el historial por id")
    public CitaHistorial buscarHistorialPorId(Integer id){
        return citaHistorialRepo.findById(id).get();
    }

    @Schema (description = "metodo para buscar cita por id")
    public Cita buscarCitaPorId(Integer id){
        return citaRepo.findById(id).get();
    }

    @Schema (description = "metodo para buscar cita por usuario")
    public  List<Cita> buscarCitasPorUsuario(Integer id){
        return citaRepo.findByIdUsuario(id);
    }

    @Schema (description = "metodo para buscar historial por usuario")
    public CitaHistorial buscarHistorialPorUsuario(Cita cita){
        return citaHistorialRepo.findByCita(cita);
    }

    @Schema (description = "metodo para modificar la cita")
    public void modificarCita(Cita cita){
        Cita citaViejo = citaRepo.findById(cita.getId()).get();
        citaViejo.setFecha(cita.getFecha());
        citaRepo.save(citaViejo);
    }

    @Schema (description = "metodo para eliminar cita")
    public void eliminarCita(Integer id){
        Cita cita = citaRepo.findById(id).get();
        //cancelar deja la cita como no vigente, sin importar si la fecha ya paso
        cita.setVigencia(false);
        citaRepo.save(cita);
    }
}