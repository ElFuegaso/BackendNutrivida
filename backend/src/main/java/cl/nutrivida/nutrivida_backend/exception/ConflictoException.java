package cl.nutrivida.nutrivida_backend.exception;

/** El dato choca con otro ya guardado, por ejemplo un RUN repetido (responde 409). */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
