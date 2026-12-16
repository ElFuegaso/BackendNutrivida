package cl.nutrivida.nutrivida_backend.security;

import cl.nutrivida.nutrivida_backend.model.Cliente;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Crea y lee los tokens JWT (firmados con HS256). */
@Service
public class TokenService {

    private final SecretKey clave;
    private final long duracionMs;

    public TokenService(@Value("${nutrivida.jwt.secret}") String secreto,
                        @Value("${nutrivida.jwt.expiracion-ms}") long duracionMs) {
        // HS256 necesita al menos 32 bytes; si el secreto es más corto la app no arranca
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracionMs = duracionMs;
    }

    /** subject = id del cliente; además lleva el correo y el rol. */
    public String generar(Cliente cliente) {
        Date ahora = new Date();
        String rol = cliente.getRol() == null ? Cliente.ROL_CLIENTE : cliente.getRol();
        return Jwts.builder()
                .subject(String.valueOf(cliente.getId()))
                .claim("correo", cliente.getCorreo())
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs))
                .signWith(clave)
                .compact();
    }

    /** Verifica firma y vencimiento. Lanza JwtException si el token no sirve. */
    public Claims leer(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getDuracionMs() {
        return duracionMs;
    }
}
