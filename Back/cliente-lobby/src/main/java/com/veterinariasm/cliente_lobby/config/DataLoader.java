package com.veterinariasm.cliente_lobby.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.veterinariasm.cliente_lobby.dto.AdminDTO;
import com.veterinariasm.cliente_lobby.dto.UserDTO;
import com.veterinariasm.cliente_lobby.repo.AdminRepo;
import com.veterinariasm.cliente_lobby.repo.UserRepo;
import com.veterinariasm.cliente_lobby.service.LobbyService;

@Configuration 
public class DataLoader {
    //crea una cuenta de administrador al iniciar si todavia no existe ninguna
    //correo: admin@sanmarcos.cl  -  contrasena: admin1234
    @Bean 
    CommandLineRunner initAdminDataBase(AdminRepo repo, LobbyService service){
        return args->{
            if (repo.count() == 0) {
                service.crearAdmin(new AdminDTO("admin@sanmarcos.cl","admin1234"),"Administrador","San Marcos",12345678);
            }
        };
    }

    //crea un cliente de prueba si todavia no hay usuarios
    //correo: cliente@gmail.com  -  contrasena: cliente1234
    @Bean 
    CommandLineRunner initUserDataBase(UserRepo repo, LobbyService service){
        return args->{
            if (repo.count() == 0) {
                service.crearUser(new UserDTO("cliente@gmail.com","cliente1234"),"Cliente","De Prueba","Calle 123, Lampa",12345678);
            }
        };
    }
}
