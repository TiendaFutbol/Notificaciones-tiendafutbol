package cl.tienda.ms.notificaciones.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    String clave = "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff";
    String otraClave = "ffeeddccbbaa99887766554433221100ffeeddccbbaa99887766554433221100";
    JwtService servicio = new JwtService(clave);

    // Token como el que entrega ms-identidad
    String token(String claveFirma) {
        return Jwts.builder()
                .setIssuer("ms-identidad").setSubject("1")
                .claim("tipo", "access").claim("correo", "ana@correo.cl")
                .claim("rol", "cliente").claim("usuarioId", 1L)
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(HexFormat.of().parseHex(claveFirma)))
                .compact();
    }

    @Test
    void aceptaUnTokenValido() {
        assertEquals("ana@correo.cl", servicio.validarToken(token(clave)).get("correo"));
    }

    @Test
    void rechazaUnTokenFirmadoConOtraClave() {
        assertThrows(Exception.class, () -> servicio.validarToken(token(otraClave)));
    }

    @Test
    void rechazaUnaClaveSecretaCorta() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("abcd"));
    }
}
