package com.veterinariasm.cliente_lobby.service;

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
import org.springframework.security.crypto.password.PasswordEncoder;

import com.veterinariasm.cliente_lobby.dto.AdminDTO;
import com.veterinariasm.cliente_lobby.dto.UserDTO;
import com.veterinariasm.cliente_lobby.model.Admin;
import com.veterinariasm.cliente_lobby.model.User;
import com.veterinariasm.cliente_lobby.repo.AdminRepo;
import com.veterinariasm.cliente_lobby.repo.UserRepo;

@ExtendWith(MockitoExtension.class)
class LobbyServiceTest {

    @Mock
    private AdminRepo repoAdmin;

    @Mock
    private UserRepo repoUser;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private LobbyService lobbyService;

    private User userFalso;
    private Admin adminFalso;
    private UserDTO userDTOFalso;
    private AdminDTO adminDTOFalso;

    @BeforeEach
    void setUp() {
        userFalso = new User();
        userFalso.setId(1);
        userFalso.setCorreo("cliente@correo.cl");
        userFalso.setContrasena("hashPass123");
        userFalso.setNombre("Ana");
        userFalso.setApellido("Soto");
        userFalso.setDireccion("Av. Siempre Viva 123");
        userFalso.setTelefono(987654321);
        userFalso.setActivo(true);
        userFalso.setTipo(false);

        adminFalso = new Admin();
        adminFalso.setId(1);
        adminFalso.setCorreo("admin@correo.cl");
        adminFalso.setContrasena("hashAdmin123");
        adminFalso.setNombre("Carlos");
        adminFalso.setApellido("Rojas");
        adminFalso.setTelefono(912345678);
        adminFalso.setActivo(true);

        userDTOFalso = new UserDTO("cliente@correo.cl", "123456");
        adminDTOFalso = new AdminDTO("admin@correo.cl", "admin123");
    }

    @Test
    void debeIniciarSesionUserCuandoCredencialesYEstadoSonValidos() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(passwordEncoder.matches("123456", "hashPass123")).thenReturn(true);

        assertTrue(lobbyService.loginUser(userDTOFalso));
        verify(repoUser, times(1)).findByCorreo("cliente@correo.cl");
        verify(passwordEncoder, times(1)).matches("123456", "hashPass123");
    }

    @Test
    void noDebeIniciarSesionUserCuandoContrasenaEsIncorrecta() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(passwordEncoder.matches("123456", "hashPass123")).thenReturn(false);

        assertFalse(lobbyService.loginUser(userDTOFalso));
    }

    @Test
    void noDebeIniciarSesionUserCuandoEstaInactivo() {
        userFalso.setActivo(false);
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);

        assertFalse(lobbyService.loginUser(userDTOFalso));
        // una cuenta inactiva se rechaza antes de comparar la contrasena
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void noDebeIniciarSesionAdminCuandoEstaInactivo() {
        adminFalso.setActivo(false);
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);

        assertFalse(lobbyService.loginAdmin(adminDTOFalso));
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void noDebeIniciarSesionUserNiAdminCuandoElCorreoNoExiste() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(null);
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(null);

        assertFalse(lobbyService.loginUser(userDTOFalso));
        assertFalse(lobbyService.loginAdmin(adminDTOFalso));
    }

    @Test
    void debeAutenticarUserYDevolverLaCuentaSiLosDatosSonValidos() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(passwordEncoder.matches("123456", "hashPass123")).thenReturn(true);

        assertEquals(userFalso, lobbyService.autenticarUser(userDTOFalso));
    }

    @Test
    void debeDevolverNullEnAutenticarUserConContrasenaIncorrectaODatosNulos() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(passwordEncoder.matches("123456", "hashPass123")).thenReturn(false);

        assertNull(lobbyService.autenticarUser(userDTOFalso));
        assertNull(lobbyService.autenticarUser(null));
        assertNull(lobbyService.autenticarUser(new UserDTO(null, "123456")));
        assertNull(lobbyService.autenticarUser(new UserDTO("cliente@correo.cl", null)));
    }

    @Test
    void debeAutenticarAdminYDevolverLaCuentaSiLosDatosSonValidos() {
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);
        when(passwordEncoder.matches("admin123", "hashAdmin123")).thenReturn(true);

        assertEquals(adminFalso, lobbyService.autenticarAdmin(adminDTOFalso));
    }

    @Test
    void debeDevolverNullEnAutenticarAdminConContrasenaIncorrectaODatosNulos() {
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);
        when(passwordEncoder.matches("admin123", "hashAdmin123")).thenReturn(false);

        assertNull(lobbyService.autenticarAdmin(adminDTOFalso));
        assertNull(lobbyService.autenticarAdmin(null));
        assertNull(lobbyService.autenticarAdmin(new AdminDTO(null, "admin123")));
        assertNull(lobbyService.autenticarAdmin(new AdminDTO("admin@correo.cl", null)));
    }

    @Test
    void debeIndicarSiYaExisteUnUserConEseCorreo() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(repoUser.findByCorreo("libre@correo.cl")).thenReturn(null);

        assertTrue(lobbyService.existeUserConCorreo("cliente@correo.cl"));
        assertFalse(lobbyService.existeUserConCorreo("libre@correo.cl"));
        assertFalse(lobbyService.existeUserConCorreo(null));
    }

    @Test
    void debeIniciarSesionAdminCuandoCredencialesYEstadoSonValidos() {
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);
        when(passwordEncoder.matches("admin123", "hashAdmin123")).thenReturn(true);

        assertTrue(lobbyService.loginAdmin(adminDTOFalso));
        verify(repoAdmin, times(1)).findByCorreo("admin@correo.cl");
        verify(passwordEncoder, times(1)).matches("admin123", "hashAdmin123");
    }

    @Test
    void noDebeIniciarSesionAdminCuandoContrasenaEsIncorrecta() {
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);
        when(passwordEncoder.matches("admin123", "hashAdmin123")).thenReturn(false);

        assertFalse(lobbyService.loginAdmin(adminDTOFalso));
    }

    @Test
    void debeRegistrarUserCuandoEsValidoYRetornarNullSiNo() {
        UserDTO valido = lobbyService.registroUser(true, "nuevo@correo.cl", "clave123");
        assertNotNull(valido);
        assertEquals("nuevo@correo.cl", valido.getCorreo());
        assertEquals("clave123", valido.getContrasena());

        assertNull(lobbyService.registroUser(false, "nuevo@correo.cl", "clave123"));
    }

    @Test
    void debeCrearUserConContrasenaEncriptada() {
        when(passwordEncoder.encode("123456")).thenReturn("encodedPass");
        when(repoUser.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User creado = lobbyService.crearUser(
                userDTOFalso, "Ana", "Soto", "Calle 1", 911112222);

        assertNotNull(creado);
        assertEquals("Ana", creado.getNombre());
        assertEquals("Soto", creado.getApellido());
        assertEquals("Calle 1", creado.getDireccion());
        assertEquals(911112222, creado.getTelefono());
        assertEquals("cliente@correo.cl", creado.getCorreo());
        assertEquals("encodedPass", creado.getContrasena());
        assertNotNull(creado.getFechaIngreso());
        assertFalse(creado.getTipo());
        assertTrue(creado.getActivo());
        verify(repoUser, times(1)).save(any(User.class));
    }

    @Test
    void debeRegistrarAdminCuandoEsValidoYRetornarNullSiNo() {
        AdminDTO valido = lobbyService.registroAdmin(true, "admin2@correo.cl", "claveAdmin");
        assertNotNull(valido);
        assertEquals("admin2@correo.cl", valido.getCorreo());
        assertEquals("claveAdmin", valido.getContrasena());

        assertNull(lobbyService.registroAdmin(false, "admin2@correo.cl", "claveAdmin"));
    }

    @Test
    void debeCrearAdminConContrasenaEncriptada() {
        when(passwordEncoder.encode("admin123")).thenReturn("encodedAdmin");
        when(repoAdmin.save(any(Admin.class))).thenAnswer(inv -> inv.getArgument(0));

        Admin creado = lobbyService.crearAdmin(adminDTOFalso, "Carlos", "Rojas", 912345678);

        assertNotNull(creado);
        assertEquals("admin@correo.cl", creado.getCorreo());
        assertEquals("encodedAdmin", creado.getContrasena());
        assertEquals("Carlos", creado.getNombre());
        assertEquals("Rojas", creado.getApellido());
        assertEquals(912345678, creado.getTelefono());
        assertNotNull(creado.getFechaIngreso());
        assertTrue(creado.getActivo());
        verify(repoAdmin, times(1)).save(any(Admin.class));
    }

    @Test
    void debeRetornarNullEnCrearUserYCrearAdminCuandoElDTOEsNulo() {
        assertNull(lobbyService.crearUser(null, "Ana", "Soto", "Calle 1", 911112222));
        assertNull(lobbyService.crearAdmin(null, "Carlos", "Rojas", 912345678));
        verify(repoUser, never()).save(any(User.class));
        verify(repoAdmin, never()).save(any(Admin.class));
    }

    @Test
    void debeDesactivarUserEnDeleteUser() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(repoUser.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        lobbyService.deleteUser(userDTOFalso);

        assertFalse(userFalso.getActivo());
        verify(repoUser, times(1)).save(userFalso);
    }

    @Test
    void debeDesactivarAdminEnDeleteAdmin() {
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);
        when(repoAdmin.save(any(Admin.class))).thenAnswer(inv -> inv.getArgument(0));

        lobbyService.deleteAdmin(adminDTOFalso);

        assertFalse(adminFalso.getActivo());
        verify(repoAdmin, times(1)).save(adminFalso);
    }

    @Test
    void debeActualizarUserSinCambiarCorreoNiContrasena() {
        User datosActualizados = new User();
        datosActualizados.setId(1);
        datosActualizados.setNombre("Ana María");
        datosActualizados.setApellido("Soto Pérez");
        datosActualizados.setDireccion("Nueva Dir 456");
        datosActualizados.setTelefono(955556666);

        when(repoUser.findById(1)).thenReturn(Optional.of(userFalso));
        when(repoUser.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        lobbyService.updateUser(datosActualizados);

        assertEquals("Ana María", userFalso.getNombre());
        assertEquals("Soto Pérez", userFalso.getApellido());
        assertEquals("Nueva Dir 456", userFalso.getDireccion());
        assertEquals(955556666, userFalso.getTelefono());
        assertEquals("cliente@correo.cl", userFalso.getCorreo());
        assertEquals("hashPass123", userFalso.getContrasena());
        verify(repoUser, times(1)).save(userFalso);
    }

    @Test
    void debeActualizarAdmin() {
        Admin datosActualizados = new Admin();
        datosActualizados.setId(1);
        datosActualizados.setNombre("Carlos Alberto");
        datosActualizados.setApellido("Rojas Díaz");
        datosActualizados.setTelefono(944443333);

        when(repoAdmin.findById(1)).thenReturn(Optional.of(adminFalso));
        when(repoAdmin.save(any(Admin.class))).thenAnswer(inv -> inv.getArgument(0));

        lobbyService.updateAdmin(datosActualizados);

        assertEquals("Carlos Alberto", adminFalso.getNombre());
        assertEquals("Rojas Díaz", adminFalso.getApellido());
        assertEquals(944443333, adminFalso.getTelefono());
        verify(repoAdmin, times(1)).save(adminFalso);
    }

    @Test
    void debeBuscarUsersYAdminsPorIdCorreoYListados() {
        List<User> users = List.of(userFalso);
        List<Admin> admins = List.of(adminFalso);

        when(repoUser.findById(1)).thenReturn(Optional.of(userFalso));
        when(repoAdmin.findById(1)).thenReturn(Optional.of(adminFalso));
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);
        when(repoUser.findAll()).thenReturn(users);
        when(repoAdmin.findAll()).thenReturn(admins);

        assertEquals(Optional.of(userFalso), lobbyService.buscarUser(1));
        assertEquals(Optional.of(adminFalso), lobbyService.buscarAdmin(1));
        assertEquals(Optional.of(userFalso), lobbyService.buscarUserPorCorreo("cliente@correo.cl"));
        assertEquals(Optional.of(adminFalso), lobbyService.buscarAdminPorCorreo("admin@correo.cl"));
        assertEquals(users, lobbyService.todosLosUsers());
        assertEquals(admins, lobbyService.todosLosAdmins());
    }

    @Test
    void debeDevolverOptionalVacioAlBuscarPorCorreoUnaCuentaInexistente() {
        when(repoUser.findByCorreo("nadie@correo.cl")).thenReturn(null);
        when(repoAdmin.findByCorreo("nadie@correo.cl")).thenReturn(null);

        assertTrue(lobbyService.buscarUserPorCorreo("nadie@correo.cl").isEmpty());
        assertTrue(lobbyService.buscarAdminPorCorreo("nadie@correo.cl").isEmpty());
    }

    @Test
    void debeSetearVeterinario() {
        when(repoUser.findById(1)).thenReturn(Optional.of(userFalso));
        when(repoUser.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User actualizado = lobbyService.setearVeterinario(1);

        assertNotNull(actualizado);
        assertTrue(actualizado.getTipo());
        verify(repoUser, times(1)).save(userFalso);
    }

    @Test
    void debeCambiarContrasenaDeUserYAdmin() {
        when(repoUser.findByCorreo("cliente@correo.cl")).thenReturn(userFalso);
        when(passwordEncoder.encode("123456")).thenReturn("nuevoHashUser");
        when(repoUser.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        lobbyService.cambiarContraUser(userDTOFalso);

        assertEquals("nuevoHashUser", userFalso.getContrasena());
        verify(repoUser, times(1)).save(userFalso);

        when(repoAdmin.findByCorreo("admin@correo.cl")).thenReturn(adminFalso);
        when(passwordEncoder.encode("admin123")).thenReturn("nuevoHashAdmin");
        when(repoAdmin.save(any(Admin.class))).thenAnswer(inv -> inv.getArgument(0));

        lobbyService.cambiarContraAdmin(adminDTOFalso);

        assertEquals("nuevoHashAdmin", adminFalso.getContrasena());
        verify(repoAdmin, times(1)).save(adminFalso);
    }
}