package com.veterinariasm.cliente_lobby.controller;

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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.veterinariasm.cliente_lobby.dto.AdminDTO;
import com.veterinariasm.cliente_lobby.dto.AdminRegistroDTO;
import com.veterinariasm.cliente_lobby.dto.UserDTO;
import com.veterinariasm.cliente_lobby.dto.UserRegistroDTO;
import com.veterinariasm.cliente_lobby.model.Admin;
import com.veterinariasm.cliente_lobby.model.User;
import com.veterinariasm.cliente_lobby.service.LobbyService;

@ExtendWith(MockitoExtension.class)
class ControllerTest {

    @Mock
    private LobbyService service;

    @InjectMocks
    private Controller controller;

    private User userFalso;
    private Admin adminFalso;
    private UserDTO userDTOFalso;
    private AdminDTO adminDTOFalso;

    @BeforeEach
    void setUp() {
        userFalso = new User();
        userFalso.setId(1);
        userFalso.setCorreo("cliente@correo.cl");
        userFalso.setNombre("Ana");
        userFalso.setApellido("Soto");
        userFalso.setDireccion("Av. Siempre Viva 123");
        userFalso.setTelefono(987654321);
        userFalso.setActivo(true);
        userFalso.setTipo(false);

        adminFalso = new Admin();
        adminFalso.setId(1);
        adminFalso.setCorreo("admin@correo.cl");
        adminFalso.setNombre("Carlos");
        adminFalso.setApellido("Rojas");
        adminFalso.setTelefono(912345678);
        adminFalso.setActivo(true);

        userDTOFalso = new UserDTO("cliente@correo.cl", "123456");
        adminDTOFalso = new AdminDTO("admin@correo.cl", "admin123");
    }

    @Test
    void debeRetornarTrueEnLoginUserCuandoCredencialesSonValidas() {
        when(service.loginUser(userDTOFalso)).thenReturn(true);

        ResponseEntity<Boolean> response = controller.loginUser(userDTOFalso);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.TRUE, response.getBody());
    }

    @Test
    void debeRetornarFalseEnLoginUserCuandoCredencialesNoSonValidas() {
        when(service.loginUser(userDTOFalso)).thenReturn(false);

        ResponseEntity<Boolean> response = controller.loginUser(userDTOFalso);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody());
    }

    @Test
    void debeRetornarBadRequestEnLoginUserCuandoOcurreExcepcion() {
        when(service.loginUser(userDTOFalso)).thenThrow(new RuntimeException("Error BD"));

        ResponseEntity<Boolean> response = controller.loginUser(userDTOFalso);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody());
    }

    @Test
    void debeRetornarTrueYFalseEnLoginAdmin() {
        when(service.loginAdmin(adminDTOFalso)).thenReturn(true);
        ResponseEntity<Boolean> okResp = controller.loginAdmin(adminDTOFalso);
        assertEquals(HttpStatus.OK, okResp.getStatusCode());
        assertEquals(Boolean.TRUE, okResp.getBody());

        when(service.loginAdmin(adminDTOFalso)).thenReturn(false);
        ResponseEntity<Boolean> falseResp = controller.loginAdmin(adminDTOFalso);
        assertEquals(HttpStatus.OK, falseResp.getStatusCode());
        assertEquals(Boolean.FALSE, falseResp.getBody());
    }

    @Test
    void debeRetornarBadRequestEnLoginAdminCuandoOcurreExcepcion() {
        when(service.loginAdmin(adminDTOFalso)).thenThrow(new RuntimeException("Error"));

        ResponseEntity<Boolean> response = controller.loginAdmin(adminDTOFalso);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody());
    }

    @Test
    void debeRegistrarUserCorrectamente() {
        UserRegistroDTO dto = new UserRegistroDTO();
        dto.setCorreo("nuevo@correo.cl");
        dto.setContrasena("123456");
        dto.setNombre("Ana");
        dto.setApellido("Soto");
        dto.setDireccion("Calle 1");
        dto.setTelefono(911112222);

        when(service.registroUser(true, "nuevo@correo.cl", "123456")).thenReturn(userDTOFalso);
        when(service.crearUser(any(), any(), any(), any(), any())).thenReturn(userFalso);

        ResponseEntity<Void> response = controller.registroUser(true, dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).crearUser(userDTOFalso, "Ana", "Soto", "Calle 1", 911112222);
    }

    @Test
    void debeRetornarBadRequestEnRegistroUserCuandoFallaServicio() {
        UserRegistroDTO dto = new UserRegistroDTO();
        when(service.registroUser(any(), any(), any())).thenThrow(new RuntimeException("Error"));

        ResponseEntity<Void> response = controller.registroUser(true, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void debeRegistrarAdminCorrectamente() {
        AdminRegistroDTO dto = new AdminRegistroDTO();
        dto.setCorreo("admin2@correo.cl");
        dto.setContrasena("clave123");
        dto.setNombre("Carlos");
        dto.setApellido("Rojas");
        dto.setTelefono(922223333);

        when(service.registroAdmin(true, "admin2@correo.cl", "clave123")).thenReturn(adminDTOFalso);
        when(service.crearAdmin(any(), any(), any(), any())).thenReturn(adminFalso);

        ResponseEntity<Void> response = controller.registroAdmin(true, dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(service, times(1)).crearAdmin(adminDTOFalso, "Carlos", "Rojas", 922223333);
    }

    @Test
    void debeRetornarBadRequestEnRegistroAdminCuandoFallaServicio() {
        AdminRegistroDTO dto = new AdminRegistroDTO();
        when(service.registroAdmin(any(), any(), any())).thenThrow(new RuntimeException("Error"));

        ResponseEntity<Void> response = controller.registroAdmin(true, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void debeObtenerUserPorIdYManejarExcepcion() {
        when(service.buscarUser(1)).thenReturn(Optional.of(userFalso));

        ResponseEntity<User> okResp = controller.getUser(1);
        assertEquals(HttpStatus.OK, okResp.getStatusCode());
        assertEquals(userFalso, okResp.getBody());

        when(service.buscarUser(99)).thenReturn(Optional.empty());
        ResponseEntity<User> errResp = controller.getUser(99);
        assertEquals(HttpStatus.BAD_REQUEST, errResp.getStatusCode());
    }

    @Test
    void debeObtenerAdminPorIdYManejarExcepcion() {
        when(service.buscarAdmin(1)).thenReturn(Optional.of(adminFalso));

        ResponseEntity<Admin> okResp = controller.getAdmin(1);
        assertEquals(HttpStatus.OK, okResp.getStatusCode());
        assertEquals(adminFalso, okResp.getBody());

        when(service.buscarAdmin(99)).thenReturn(Optional.empty());
        ResponseEntity<Admin> errResp = controller.getAdmin(99);
        assertEquals(HttpStatus.BAD_REQUEST, errResp.getStatusCode());
    }

    @Test
    void debeActualizarUserYAdmin() {
        doNothing().when(service).updateUser(userFalso);
        ResponseEntity<Void> userResp = controller.updateUser(userFalso);
        assertEquals(HttpStatus.ACCEPTED, userResp.getStatusCode());
        verify(service, times(1)).updateUser(userFalso);

        doNothing().when(service).updateAdmin(adminFalso);
        ResponseEntity<Void> adminResp = controller.updateAdmin(adminFalso);
        assertEquals(HttpStatus.ACCEPTED, adminResp.getStatusCode());
        verify(service, times(1)).updateAdmin(adminFalso);
    }

    @Test
    void debeRetornarBadRequestAlActualizarUserOAdminSiFalla() {
        doThrow(new RuntimeException()).when(service).updateUser(userFalso);
        assertEquals(HttpStatus.BAD_REQUEST, controller.updateUser(userFalso).getStatusCode());

        doThrow(new RuntimeException()).when(service).updateAdmin(adminFalso);
        assertEquals(HttpStatus.BAD_REQUEST, controller.updateAdmin(adminFalso).getStatusCode());
    }

    @Test
    void debeDesactivarUserYAdmin() {
        doNothing().when(service).deleteUser(userDTOFalso);
        assertEquals(HttpStatus.NO_CONTENT, controller.deleteUser(userDTOFalso).getStatusCode());
        verify(service, times(1)).deleteUser(userDTOFalso);

        doNothing().when(service).deleteAdmin(adminDTOFalso);
        assertEquals(HttpStatus.NO_CONTENT, controller.deleteAdmin(adminDTOFalso).getStatusCode());
        verify(service, times(1)).deleteAdmin(adminDTOFalso);
    }

    @Test
    void debeRetornarNotFoundAlDesactivarUserOAdminSiFalla() {
        doThrow(new RuntimeException()).when(service).deleteUser(userDTOFalso);
        assertEquals(HttpStatus.NOT_FOUND, controller.deleteUser(userDTOFalso).getStatusCode());

        doThrow(new RuntimeException()).when(service).deleteAdmin(adminDTOFalso);
        assertEquals(HttpStatus.NOT_FOUND, controller.deleteAdmin(adminDTOFalso).getStatusCode());
    }

    @Test
    void debeListarUsersYAdmins() {
        List<User> users = List.of(userFalso);
        List<Admin> admins = List.of(adminFalso);

        when(service.todosLosUsers()).thenReturn(users);
        ResponseEntity<List<User>> usersResp = controller.listUsers();
        assertEquals(HttpStatus.OK, usersResp.getStatusCode());
        assertEquals(users, usersResp.getBody());

        when(service.todosLosAdmins()).thenReturn(admins);
        ResponseEntity<List<Admin>> adminsResp = controller.listAdmins();
        assertEquals(HttpStatus.OK, adminsResp.getStatusCode());
        assertEquals(admins, adminsResp.getBody());
    }

    @Test
    void debeSetearVeterinario() {
        userFalso.setTipo(true);
        when(service.setearVeterinario(1)).thenReturn(userFalso);

        ResponseEntity<User> response = controller.setVeterinario(1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(userFalso, response.getBody());
        assertTrue(response.getBody().getTipo());
    }

    @Test
    void debeRecuperarContrasenaDeUserYAdmin() {
        doNothing().when(service).cambiarContraUser(userDTOFalso);
        assertEquals(HttpStatus.NO_CONTENT, controller.recuperarUser(userDTOFalso).getStatusCode());
        verify(service, times(1)).cambiarContraUser(userDTOFalso);

        doNothing().when(service).cambiarContraAdmin(adminDTOFalso);
        assertEquals(HttpStatus.NO_CONTENT, controller.recuperarAdmin(adminDTOFalso).getStatusCode());
        verify(service, times(1)).cambiarContraAdmin(adminDTOFalso);
    }
}