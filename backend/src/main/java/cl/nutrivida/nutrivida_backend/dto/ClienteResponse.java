package cl.nutrivida.nutrivida_backend.dto;

import cl.nutrivida.nutrivida_backend.model.Cliente;

/** Lo que se devuelve de un paciente: nunca incluye la contraseña. */
public record ClienteResponse(
        Long id,
        String run,
        String nombre,
        String correo,
        String region,
        String comuna,
        String objetivo,
        String rol) {

    public static ClienteResponse desde(Cliente c) {
        return new ClienteResponse(c.getId(), c.getRun(), c.getNombre(), c.getCorreo(),
                c.getRegion(), c.getComuna(), c.getObjetivo(), c.getRol());
    }
}
