package cl.nutrivida.nutrivida_backend.dto;

/** Token JWT más los datos del usuario que inició sesión. */
public record LoginResponse(String token, String tipo, long expiraEnMs, ClienteResponse usuario) {
}
