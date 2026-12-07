package com.veterinariasm.cliente_lobby.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * JWT estandar (HS256): cabecera.payload.firma, cada parte en Base64URL.
 * La firma es HMAC-SHA256 con una clave secreta que comparten lobby (que crea el token) y gateway (que lo valida).
 * Se implementa solo con clases del JDK, el token se puede revisar en https://jwt.io
 */
@Component
public class JwtUtil {

    // datos que viajan dentro del token
    public static class Datos {
        public final Integer id;
        public final String correo;
        public final String rol;
        public Datos(Integer id, String correo, String rol) {
            this.id = id;
            this.correo = correo;
            this.rol = rol;
        }
    }

    private static final String CABECERA = base64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    private final byte[] clave;
    private final long duracionSegundos;

    public JwtUtil(@Value("${jwt.secret}") String secreto, @Value("${jwt.minutos:120}") long minutos) {
        if (secreto == null || secreto.length() < 32) {
            throw new IllegalArgumentException("jwt.secret debe tener al menos 32 caracteres");
        }
        this.clave = secreto.getBytes(StandardCharsets.UTF_8);
        this.duracionSegundos = minutos * 60;
    }

    //crea un token firmado con el id, correo y rol del usuario
    public String generar(Integer id, String correo, String rol) {
        long ahora = System.currentTimeMillis() / 1000;
        String json = "{\"sub\":\"" + escapar(correo) + "\",\"id\":" + id + ",\"rol\":\"" + rol + "\",\"iat\":" + ahora + ",\"exp\":" + (ahora + duracionSegundos) + "}";
        String payload = base64(json.getBytes(StandardCharsets.UTF_8));
        String firmado = CABECERA + "." + payload;
        return firmado + "." + base64(firmar(firmado));
    }

    //devuelve los datos del token, o null si esta mal formado, la firma no coincide o ya vencio
    public Datos validar(String token) {
        try {
            if (token == null) {
                return null;
            }
            String[] partes = token.split("\\.", -1);
            if (partes.length != 3 || !CABECERA.equals(partes[0])) {
                return null;
            }
            byte[] esperada = firmar(partes[0] + "." + partes[1]);
            byte[] recibida = Base64.getUrlDecoder().decode(partes[2]);
            if (!MessageDigest.isEqual(esperada, recibida)) {
                return null;
            }
            String json = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);
            Long exp = numero(json, "exp");
            Long id = numero(json, "id");
            String rol = texto(json, "rol");
            String correo = texto(json, "sub");
            if (exp == null || id == null || rol == null || correo == null) {
                return null;
            }
            if (exp < System.currentTimeMillis() / 1000) {
                return null;
            }
            return new Datos(id.intValue(), desescapar(correo), rol);
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] firmar(String texto) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clave, "HmacSHA256"));
            return mac.doFinal(texto.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo firmar el token", e);
        }
    }

    private static String base64(byte[] datos) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(datos);
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String desescapar(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static Long numero(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\":(\\d+)").matcher(json);
        return m.find() ? Long.parseLong(m.group(1)) : null;
    }

    private static String texto(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\":\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }
}
