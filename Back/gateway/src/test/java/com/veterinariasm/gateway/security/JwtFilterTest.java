package com.veterinariasm.gateway.security;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.servlet.ServletException;

/**
 * Prueba las reglas de acceso del Gateway sin levantar Spring ni los demas servicios:
 * se crea el filtro con un JwtUtil real y se le entregan peticiones simuladas.
 */
class JwtFilterTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-32-caracteres-123";

    private JwtFilter filtro;
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRETO, 120);
        filtro = new JwtFilter();
        ReflectionTestUtils.setField(filtro, "jwtUtil", jwtUtil);
    }

    private String token(String rol) {
        return jwtUtil.generar(1, "prueba@correo.cl", rol);
    }

    // ejecuta el filtro y devuelve el codigo HTTP (200 si la peticion paso al microservicio)
    private int ejecutar(String metodo, String ruta, String token) throws ServletException, IOException {
        MockHttpServletRequest peticion = new MockHttpServletRequest(metodo, ruta);
        if (token != null) {
            peticion.addHeader("Authorization", "Bearer " + token);
        }
        MockHttpServletResponse respuesta = new MockHttpServletResponse();
        MockFilterChain cadena = new MockFilterChain();

        filtro.doFilter(peticion, respuesta, cadena);

        boolean paso = cadena.getRequest() != null;
        return paso ? 200 : respuesta.getStatus();
    }

    @Test
    void debeDejarPasarLasRutasPublicasSinToken() throws Exception {
        assertEquals(200, ejecutar("POST", "/lobby/login", null));
        assertEquals(200, ejecutar("POST", "/lobby/login/admin", null));
        assertEquals(200, ejecutar("POST", "/lobby/registro", null));
        assertEquals(200, ejecutar("POST", "/lobby/verificar/user", null));
        assertEquals(200, ejecutar("PATCH", "/lobby/recuperar/user", null));
        assertEquals(200, ejecutar("GET", "/catalogo/medicamentos", null));
        assertEquals(200, ejecutar("GET", "/catalogo/servicios/5", null));
    }

    @Test
    void debeDejarPasarLasPeticionesOptionsDelNavegadorSinToken() throws Exception {
        assertEquals(200, ejecutar("OPTIONS", "/compra/1/agrmed/5", null));
    }

    @Test
    void debeResponder401SiFaltaElTokenEnUnaRutaPrivada() throws Exception {
        assertEquals(401, ejecutar("GET", "/ficha/1", null));
        assertEquals(401, ejecutar("POST", "/compra/comprar", null));
        assertEquals(401, ejecutar("GET", "/administracion/log", null));
    }

    @Test
    void debeResponder401SiElTokenEsInvalidoOEstaMalFormado() throws Exception {
        assertEquals(401, ejecutar("GET", "/ficha/1", "token.invalido.firma"));

        JwtUtil otraClave = new JwtUtil("otra-clave-secreta-distinta-de-32-o-mas-caracteres", 120);
        assertEquals(401, ejecutar("GET", "/ficha/1", otraClave.generar(1, "x@correo.cl", "ADMIN")));
    }

    @Test
    void debeResponder401SiLaCabeceraNoEmpiezaConBearer() throws Exception {
        MockHttpServletRequest peticion = new MockHttpServletRequest("GET", "/ficha/1");
        peticion.addHeader("Authorization", token("CLIENTE"));
        MockHttpServletResponse respuesta = new MockHttpServletResponse();
        MockFilterChain cadena = new MockFilterChain();

        filtro.doFilter(peticion, respuesta, cadena);

        assertEquals(401, respuesta.getStatus());
        assertNull(cadena.getRequest());
    }

    @Test
    void debePermitirAUnClienteLasRutasPrivadasComunes() throws Exception {
        String cliente = token("CLIENTE");

        assertEquals(200, ejecutar("GET", "/ficha/1", cliente));
        assertEquals(200, ejecutar("POST", "/compra/crear", cliente));
        assertEquals(200, ejecutar("POST", "/compra/comprar", cliente));
        assertEquals(200, ejecutar("POST", "/citas/crear/1/2", cliente));
        assertEquals(200, ejecutar("PUT", "/lobby/update/user", cliente));
        assertEquals(200, ejecutar("POST", "/lobby/renovar", cliente));
    }

    @Test
    void noDebePermitirAUnClienteLasRutasDeAdministrador() throws Exception {
        String cliente = token("CLIENTE");

        assertEquals(403, ejecutar("GET", "/administracion/log", cliente));
        assertEquals(403, ejecutar("PUT", "/administracion/update/med/5", cliente));
        assertEquals(403, ejecutar("GET", "/compra/admin/boletas", cliente));
        assertEquals(403, ejecutar("POST", "/catalogo/medicamentos", cliente));
        assertEquals(403, ejecutar("DELETE", "/catalogo/medicamentos/borrar/5", cliente));
        assertEquals(403, ejecutar("GET", "/lobby/users", cliente));
        assertEquals(403, ejecutar("GET", "/lobby/admins", cliente));
        assertEquals(403, ejecutar("POST", "/lobby/registro/admin", cliente));
        assertEquals(403, ejecutar("POST", "/lobby/user/veterinario/3", cliente));
        assertEquals(403, ejecutar("DELETE", "/lobby/update/user", cliente));
    }

    @Test
    void noDebePermitirAUnClienteLasRutasDelPersonal() throws Exception {
        String cliente = token("CLIENTE");

        assertEquals(403, ejecutar("POST", "/ficha/necropsia", cliente));
        assertEquals(403, ejecutar("GET", "/ficha/necropsia", cliente));
        assertEquals(403, ejecutar("PUT", "/ficha/editar-mascota/1", cliente));
    }

    @Test
    void debePermitirAlVeterinarioLasRutasDelPersonalPeroNoLasDeAdministrador() throws Exception {
        String veterinario = token("VETERINARIO");

        assertEquals(200, ejecutar("POST", "/ficha/necropsia", veterinario));
        assertEquals(200, ejecutar("GET", "/ficha/necropsia", veterinario));
        assertEquals(200, ejecutar("PUT", "/ficha/editar-mascota/1", veterinario));
        assertEquals(403, ejecutar("GET", "/administracion/log", veterinario));
        assertEquals(403, ejecutar("POST", "/catalogo/servicios", veterinario));
    }

    @Test
    void debePermitirAlAdministradorTodasLasRutas() throws Exception {
        String admin = token("ADMIN");

        assertEquals(200, ejecutar("GET", "/administracion/log", admin));
        assertEquals(200, ejecutar("PUT", "/administracion/update/med/5", admin));
        assertEquals(200, ejecutar("GET", "/compra/admin/boletas", admin));
        assertEquals(200, ejecutar("POST", "/catalogo/medicamentos", admin));
        assertEquals(200, ejecutar("GET", "/lobby/users", admin));
        assertEquals(200, ejecutar("POST", "/lobby/user/veterinario/3", admin));
        assertEquals(200, ejecutar("POST", "/ficha/necropsia", admin));
        assertEquals(200, ejecutar("DELETE", "/lobby/update/user", admin));
    }
}
