package com.veterinariasm.cliente_lobby.security;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtUtilTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-32-caracteres-123";

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRETO, 120);
    }

    @Test
    void debeGenerarUnTokenConTresPartes() {
        String token = jwtUtil.generar(1, "cliente@correo.cl", "CLIENTE");

        assertNotNull(token);
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void debeValidarUnTokenRecienGeneradoYDevolverSusDatos() {
        String token = jwtUtil.generar(7, "vet@correo.cl", "VETERINARIO");

        JwtUtil.Datos datos = jwtUtil.validar(token);

        assertNotNull(datos);
        assertEquals(7, datos.id);
        assertEquals("vet@correo.cl", datos.correo);
        assertEquals("VETERINARIO", datos.rol);
    }

    @Test
    void debeConservarCorreosConCaracteresEspeciales() {
        String correo = "ana\"quote@correo.cl";

        JwtUtil.Datos datos = jwtUtil.validar(jwtUtil.generar(3, correo, "CLIENTE"));

        assertNotNull(datos);
        assertEquals(correo, datos.correo);
    }

    @Test
    void debeRechazarTokensNulosOMalFormados() {
        assertNull(jwtUtil.validar(null));
        assertNull(jwtUtil.validar(""));
        assertNull(jwtUtil.validar("abc"));
        assertNull(jwtUtil.validar("a.b"));
        assertNull(jwtUtil.validar("a.b.c"));
    }

    @Test
    void debeRechazarUnTokenCuyoContenidoFueModificado() {
        String token = jwtUtil.generar(1, "cliente@correo.cl", "CLIENTE");
        String[] partes = token.split("\\.");
        String payloadAdmin = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"cliente@correo.cl\",\"id\":1,\"rol\":\"ADMIN\",\"iat\":1,\"exp\":99999999999}"
                        .getBytes(StandardCharsets.UTF_8));

        String adulterado = partes[0] + "." + payloadAdmin + "." + partes[2];

        assertNull(jwtUtil.validar(adulterado));
    }

    @Test
    void debeRechazarUnTokenFirmadoConOtraClave() {
        JwtUtil otro = new JwtUtil("otra-clave-secreta-distinta-de-32-o-mas-caracteres", 120);
        String token = otro.generar(1, "cliente@correo.cl", "CLIENTE");

        assertNull(jwtUtil.validar(token));
    }

    @Test
    void debeRechazarUnTokenVencido() {
        JwtUtil corto = new JwtUtil(SECRETO, -1);
        String token = corto.generar(1, "cliente@correo.cl", "CLIENTE");

        assertNull(corto.validar(token));
    }

    @Test
    void debeExigirUnaClaveDeAlMenos32Caracteres() {
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil("corta", 120));
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil(null, 120));
    }
}
