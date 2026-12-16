package cl.nutrivida.nutrivida_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de registro / edición de un paciente.
 * La contraseña es obligatoria al registrar, pero opcional al actualizar (si no viene se conserva la actual).
 */
public record ClienteRequest(
        @NotBlank(message = "El RUN es obligatorio")
        @Pattern(regexp = "^\\d{7,8}[0-9kK]$", message = "El RUN debe ir sin puntos ni guion, por ejemplo 123456785") String run,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres") String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 150, message = "El correo admite hasta 150 caracteres") String correo,

        @Size(min = 4, max = 72, message = "La contraseña debe tener entre 4 y 72 caracteres") String password,

        @NotBlank(message = "La región es obligatoria")
        @Size(max = 100, message = "La región admite hasta 100 caracteres") String region,

        @NotBlank(message = "La comuna es obligatoria")
        @Size(max = 100, message = "La comuna admite hasta 100 caracteres") String comuna,

        @NotBlank(message = "El objetivo es obligatorio")
        @Size(max = 100, message = "El objetivo admite hasta 100 caracteres") String objetivo) {
}
