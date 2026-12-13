package com.veterinariasm.gateway.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro del gateway: todas las peticiones del Front pasan por aqui antes de llegar a los microservicios.
 * - Rutas publicas: no piden token (login, registro, recuperar contraseña, ver el catalogo).
 * - El resto exige un token JWT valido (401 si falta o es invalido).
 * - Algunas rutas exigen ademas un rol (403 si el rol no alcanza).
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String metodo = request.getMethod();
        String ruta = request.getRequestURI();

        if (metodo.equals("OPTIONS") || esPublica(metodo, ruta)) {
            chain.doFilter(request, response);
            return;
        }

        String cabecera = request.getHeader("Authorization");
        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Falta el token");
            return;
        }
        JwtUtil.Datos datos = jwtUtil.validar(cabecera.substring(7));
        if (datos == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalido o vencido");
            return;
        }
        if (soloAdmin(metodo, ruta) && !datos.rol.equals("ADMIN")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo administradores");
            return;
        }
        if (soloPersonal(metodo, ruta) && !datos.rol.equals("ADMIN") && !datos.rol.equals("VETERINARIO")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo personal de la veterinaria");
            return;
        }
        chain.doFilter(request, response);
    }

    //no piden token
    private boolean esPublica(String metodo, String ruta) {
        if (metodo.equals("POST") && (ruta.equals("/lobby/login") || ruta.equals("/lobby/login/admin")
                || ruta.equals("/lobby/registro") || ruta.startsWith("/lobby/verificar/"))) {
            return true;
        }
        if (metodo.equals("PATCH") && ruta.startsWith("/lobby/recuperar/")) {
            return true;
        }
        return metodo.equals("GET") && ruta.startsWith("/catalogo/");
    }

    //solo ADMIN
    private boolean soloAdmin(String metodo, String ruta) {
        if (ruta.startsWith("/administracion/") || ruta.startsWith("/compra/admin/")) {
            return true;
        }
        if (ruta.startsWith("/catalogo/")) {
            return true; // las rutas publicas (GET) ya salieron antes: aqui solo llegan crear, editar y borrar
        }
        if (metodo.equals("GET") && (ruta.equals("/lobby/users") || ruta.equals("/lobby/admins"))) {
            return true;
        }
        if (ruta.equals("/lobby/registro/admin") || ruta.startsWith("/lobby/user/veterinario/")) {
            return true;
        }
        return metodo.equals("DELETE") && ruta.startsWith("/lobby/");
    }

    //ADMIN o VETERINARIO
    private boolean soloPersonal(String metodo, String ruta) {
        return ruta.equals("/ficha/necropsia") || ruta.startsWith("/ficha/editar-mascota/");
    }
}
