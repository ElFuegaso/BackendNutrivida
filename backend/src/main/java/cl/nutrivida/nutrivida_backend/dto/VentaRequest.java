package cl.nutrivida.nutrivida_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos para registrar o actualizar una venta. La fecha la pone siempre el servidor. */
public record VentaRequest(
        Long clienteId,

        @NotNull(message = "El total es obligatorio")
        @Min(value = 0, message = "El total no puede ser negativo") Integer total,

        @Pattern(regexp = "^(PENDIENTE|CONFIRMADA|CANCELADA)$",
                message = "El estado debe ser PENDIENTE, CONFIRMADA o CANCELADA") String estado,

        @Size(max = 2000, message = "El detalle admite hasta 2000 caracteres") String detalle) {
}
