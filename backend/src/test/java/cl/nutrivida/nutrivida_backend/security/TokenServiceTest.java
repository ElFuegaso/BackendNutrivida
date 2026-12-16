package cl.nutrivida.nutrivida_backend.security;

import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.util.DatosDePrueba;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private static final String SECRETO = "secreto-de-prueba-con-mas-de-32-caracteres-ok";

    @Test
    void tokenGenerado_sePuedeLeerConSusDatos() {
        TokenService tokens = new TokenService(SECRETO, 60_000);
        Cliente cliente = DatosDePrueba.cliente(7L, "x");

        Claims datos = tokens.leer(tokens.generar(cliente));

        assertEquals("7", datos.getSubject());
        assertEquals(cliente.getCorreo(), datos.get("correo", String.class));
        assertEquals("USER", datos.get("rol", String.class));
    }

    @Test
    void tokenVencido_lanzaJwtException() {
        TokenService tokens = new TokenService(SECRETO, -1_000);
        String token = tokens.generar(DatosDePrueba.cliente(7L, "x"));

        assertThrows(JwtException.class, () -> tokens.leer(token));
    }

    @Test
    void tokenFirmadoConOtraClave_lanzaJwtException() {
        TokenService emisor = new TokenService("otro-secreto-distinto-con-mas-de-32-caracteres", 60_000);
        TokenService lector = new TokenService(SECRETO, 60_000);
        String token = emisor.generar(DatosDePrueba.cliente(7L, "x"));

        assertThrows(JwtException.class, () -> lector.leer(token));
    }
}
