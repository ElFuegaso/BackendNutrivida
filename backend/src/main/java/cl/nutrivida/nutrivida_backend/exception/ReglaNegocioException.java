package cl.nutrivida.nutrivida_backend.exception;

/** La petición es válida en formato pero incumple una regla del negocio (responde 400). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
