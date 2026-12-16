package cl.nutrivida.nutrivida_backend.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Valida el campo "imagen" de ProductoRequest: clave local o URL http(s). */
class ProductoRequestTest {

    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    private ProductoRequest conImagen(String imagen) {
        return new ProductoRequest("SRV-900", "Servicio de prueba", "Descripción de prueba",
                "Control de peso", 25000, 10, imagen);
    }

    private boolean imagenTieneError(String imagen) {
        return VALIDADOR.validate(conImagen(imagen)).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("imagen"));
    }

    @Test
    void imagen_claveLocal_esValida() {
        assertFalse(imagenTieneError("servicio1"));
    }

    @Test
    void imagen_urlHttps_esValida() {
        assertFalse(imagenTieneError("https://ejemplo.cl/fotos/nutricion.jpg?ancho=600&calidad=80"));
    }

    @Test
    void imagen_urlHttp_esValida() {
        assertFalse(imagenTieneError("http://ejemplo.cl/foto.png"));
    }

    @Test
    void imagen_nula_esValida() {
        assertFalse(imagenTieneError(null));
    }

    @Test
    void imagen_conEsquemaPeligroso_seRechaza() {
        assertTrue(imagenTieneError("javascript:alert(1)"));
    }

    @Test
    void imagen_urlConEspacios_seRechaza() {
        assertTrue(imagenTieneError("https://ejemplo.cl/mi foto.jpg"));
    }

    @Test
    void imagen_urlDeMasDe500Caracteres_seRechaza() {
        assertTrue(imagenTieneError("https://ejemplo.cl/" + "a".repeat(500)));
    }
}
