package cl.nutrivida.nutrivida_backend.exception;

/** Correo o contraseña incorrectos (responde 401). No indica cuál de los dos falló. */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Credenciales inválidas");
    }
}
