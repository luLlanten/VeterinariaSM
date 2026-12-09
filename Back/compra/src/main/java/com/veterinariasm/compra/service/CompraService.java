package com.veterinariasm.compra.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

import io.swagger.v3.oas.annotations.media.Schema;

@Service 
public class CompraService {
    @Autowired 
    private BoletaRepo boletaRepo;
    
    @Autowired 
    private CarritoRepo carritoRepo;
    
    @Autowired 
    private MedCarritoRepo medCarritoRepo;
    
    @Autowired 
    private SerCarritoRepo serCarritoRepo;

    @Autowired 
    private CatalogoClient catalogoClient;
    
    private double valor(Double numero){
        return numero == null ? 0.0 : numero;
    }

    @Schema (description = "metodo para crear carrito")
    public Carrito crearCarrito(){
        Carrito carrito=new Carrito();
        carrito.setCantidad(0);
        carrito.setTotal(0.0);
        return carritoRepo.save(carrito);
    }
    @Schema (description = "metodo para vaciar carrito")
    public void vaciarCarrito(Integer id){
        //Vacia el carrito despues de realizar una compra: borra las filas y deja el carrito en cero
        Carrito carrito=carritoRepo.findById(id).get();
        serCarritoRepo.deleteAll(serCarritoRepo.findByCarrito(carrito));
        medCarritoRepo.deleteAll(medCarritoRepo.findByCarrito(carrito));
        carrito.setCantidad(0);
        carrito.setTotal(0.0);
        carritoRepo.save(carrito);
        //Mantiene los id del cliente y el propio
    }
    @Schema (description = "metodo para agregar servicio")
    public void aniadirServicio(Integer idServ, Integer idCarrito){
        //desde servicio, se mandan los datos del servicio elegido a un sercarrito, el cual identifica al carrito 
        //luego, a medida que se crea un sercarrito, este suma los precios 
        ServicioDTO servicio = catalogoClient.getServiciosById(idServ);
        Carrito carrito=carritoRepo.findById(idCarrito).get();
        SerCarrito serCarrito=new SerCarrito();
        serCarrito.setServicioDTO(new ServicioDTO(servicio.getId(),servicio.getPrecio()));
        serCarrito.setCarrito(carrito);
        serCarritoRepo.save(serCarrito);
        carrito.setCantidad(carrito.getCantidad()+1);
        carrito.setTotal(valor(carrito.getTotal())+servicio.getPrecio());
        carritoRepo.save(carrito);
    }
    @Schema (description = "metodo para ver los servicios elegidos")
    public List<SerCarrito> verServiciosElegidos(Integer idCarrito){
        //muestra todos los servicios guareadados en el carrito
        Carrito carrito=carritoRepo.findById(idCarrito).get();
        List<SerCarrito> lista=serCarritoRepo.findByCarrito(carrito);
        return lista;
    }
    @Schema (description = "metodo para eliminar servicio")
    public void eliminarServicio(Integer idServicio,Integer idCarrito){
        //quita UNA unidad de ese servicio del carrito y descuenta su precio del total
        Carrito carrito=carritoRepo.findById(idCarrito).get();
        for (SerCarrito item:serCarritoRepo.findByCarrito(carrito)){
            if (item.getServicioDTO() != null && idServicio.equals(item.getServicioDTO().getId())){
                serCarritoRepo.delete(item);
                carrito.setCantidad(Math.max(0,carrito.getCantidad()-1));
                carrito.setTotal(Math.max(0.0,valor(carrito.getTotal())-valor(item.getServicioDTO().getPrecio())));
                carritoRepo.save(carrito);
                return;
            }
        }
    }
    //igual que servicios, pero para medicamentos
    @Schema (description = "metodo para agregar medicamento")
    public void aniadirMedicamento(Integer idMed, Integer idCarrito){
        MedicamentoDTO med = catalogoClient.getMedicamentoById(idMed);
        Carrito carrito=carritoRepo.findById(idCarrito).get();
        MedCarrito medCarrito=new MedCarrito();
        medCarrito.setMedicamentoDTO(new MedicamentoDTO(med.getId(),med.getPrecio()));
        medCarrito.setCarrito(carrito);
        medCarritoRepo.save(medCarrito);
        carrito.setCantidad(carrito.getCantidad()+1);
        carrito.setTotal(valor(carrito.getTotal())+med.getPrecio());
        carritoRepo.save(carrito);
    }
    @Schema (description = "metodo para ver medicamentos elegidos")
    public List<MedCarrito> verMedicamentosElegidos(Integer idCarrito){
        Carrito carrito=carritoRepo.findById(idCarrito).get();
        List<MedCarrito> lista=medCarritoRepo.findByCarrito(carrito);
        return lista;
    }
    @Schema (description = "metodo para eliminar medicamento")
    public void eliminarMedicamento(Integer idMedicamento,Integer idCarrito){
        Carrito carrito=carritoRepo.findById(idCarrito).get();
        for (MedCarrito item:medCarritoRepo.findByCarrito(carrito)){
            if (item.getMedicamentoDTO() != null && idMedicamento.equals(item.getMedicamentoDTO().getId())){
                medCarritoRepo.delete(item);
                carrito.setCantidad(Math.max(0,carrito.getCantidad()-1));
                carrito.setTotal(Math.max(0.0,valor(carrito.getTotal())-valor(item.getMedicamentoDTO().getPrecio())));
                carritoRepo.save(carrito);
                return;
            }
        }
    }
    @Schema (description = "metodo para comprar")
    public List<ProdCarritoDTO> comprar(Carrito carritoRecibido){
        //se usa el carrito guardado en la base de datos (no el que manda el cliente) y se guarda la boleta
        Carrito carrito=carritoRepo.findById(carritoRecibido.getId()).get();
        List<SerCarrito> listaServicios = serCarritoRepo.findByCarrito(carrito);
        List<MedCarrito> listaMedicamentos=medCarritoRepo.findByCarrito(carrito);
        if(listaServicios.isEmpty() && listaMedicamentos.isEmpty()){
            throw new IllegalStateException("El carrito esta vacio");
        }
        //1) se revisa que alcance el stock de cada medicamento antes de cobrar
        Map<Integer,Integer> unidades=new HashMap<>();
        for(MedCarrito medCarrito:listaMedicamentos){
            unidades.merge(medCarrito.getMedicamentoDTO().getId(),1,Integer::sum);
        }
        for(Map.Entry<Integer,Integer> pedido:unidades.entrySet()){
            MedicamentoStockDTO med=catalogoClient.getStockMedicamento(pedido.getKey());
            if(med.getCantidad()==null || med.getCantidad()<pedido.getValue()){
                throw new IllegalStateException("Stock insuficiente de "+med.getNombre()+": quedan "+(med.getCantidad()==null?0:med.getCantidad())+" y se pidieron "+pedido.getValue());
            }
        }
        //2) se descuenta el stock; si falla, la compra se cancela y no se genera la boleta
        List<ProdCarritoDTO> productos=new ArrayList<>();
        for (SerCarrito serCarrito:listaServicios){
            productos.add(new ProdCarritoDTO(serCarrito,null));
        }
        for(MedCarrito medCarrito:listaMedicamentos){
            productos.add(new ProdCarritoDTO(null, medCarrito));
            catalogoClient.stockMedicamento(medCarrito.getMedicamentoDTO().getId());
        }
        //3) recien con el stock descontado se guarda la boleta
        Boleta boleta = new Boleta();
        boleta.setFecha(new Date());
        boleta.setCarrito(carrito);
        boleta.setTotal(valor(carrito.getTotal()));
        boleta.setCantidad(listaServicios.size()+listaMedicamentos.size());
        boletaRepo.save(boleta);
        return productos;
        //la lista de productos tiene por objetivo ser mostrada en la boleta visual del cliente, 
        //la boleta guarda la fecha y el total; despues el controlador vacia el carrito
    }
    //metodos para admin
    @Schema (description = "metodo que muestra todas las boletas")
    public List<Boleta> todasLasBoletas(){
        return boletaRepo.findAll();
    }

    @Schema (description = "metodo para buscar boleta por id")
    public Boleta buscarBoleta(Integer id){
        return boletaRepo.findById(id).get();
    }

    @Schema (description = "metodo para buscar boletas por el carrito")
    public List<Boleta> buscarBoletasPorCarrito(Carrito carrito){
        return boletaRepo.findByCarrito(carrito);
    }


    @Schema (description = "metodo para mostrar todos los carritos")
    public List<Carrito> todosLosCarritos(){
        return carritoRepo.findAll();
    }

    @Schema (description = "metodo para buscar carrito por id")
    public Carrito buscarCarritoPorId(Integer id){
        return carritoRepo.findById(id).get();
    }
    
    @Schema (description = "metodo para buscar carrito por el usuario")
    public Carrito buscarCarritoPorUsuario(Integer id){
        return carritoRepo.findByUsuarioId(id);
    }
}
