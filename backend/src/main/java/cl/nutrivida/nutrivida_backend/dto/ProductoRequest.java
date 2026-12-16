package cl.nutrivida.nutrivida_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que se reciben para crear o actualizar un servicio del catálogo. */
public record ProductoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 30, message = "El código admite hasta 30 caracteres") String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre admite hasta 120 caracteres") String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 500, message = "La descripción admite hasta 500 caracteres") String descripcion,

        @NotBlank(message = "La categoría es obligatoria")
        @Size(max = 80, message = "La categoría admite hasta 80 caracteres") String categoria,

        @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo") Integer precio,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,

        // Una clave de imagen local (por ejemplo servicio1) o una URL que empiece con http:// o https://
        @Size(max = 500, message = "La imagen admite hasta 500 caracteres")
        @Pattern(regexp = "^([A-Za-z0-9_-]{1,50}|https?://\\S+)$", flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "La imagen debe ser una clave (por ejemplo servicio1) o una URL que empiece con http:// o https://") String imagen) {
}
