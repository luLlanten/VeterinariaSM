package com.veterinariasm.admin.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.veterinariasm.admin.dto.UserDTO;

@FeignClient (name = "cliente-lobby", path = "/lobby")
public interface LobbyClient {
    @PostMapping ("/user/veterinario/{id}")
    UserDTO setVeterinario(@PathVariable Integer id);
}
