package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.ClienteRequest;
import cl.nutrivida.nutrivida_backend.exception.ConflictoException;
import cl.nutrivida.nutrivida_backend.exception.RecursoNoEncontradoException;
import cl.nutrivida.nutrivida_backend.exception.ReglaNegocioException;
import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.repository.ClienteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository repositorio;
    private final PasswordEncoder codificador;

    public ClienteService(ClienteRepository repositorio, PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.codificador = codificador;
    }

    @Transactional(readOnly = true)
    public List<Cliente> obtenerTodos() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente", id));
    }

    /** Registra un paciente nuevo. Siempre queda con rol USER y la contraseña cifrada. */
    public Cliente registrar(ClienteRequest datos) {
        if (datos.password() == null || datos.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al registrar un cliente");
        }
        String run = normalizarRun(datos.run());
        String correo = normalizarCorreo(datos.correo());
        if (repositorio.existsByRun(run)) {
            throw new ConflictoException("Ya existe un cliente con el RUN " + run);
        }
        if (repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe un cliente con el correo " + correo);
        }

        Cliente nuevo = new Cliente();
        copiar(datos, nuevo, run, correo);
        nuevo.setPassword(codificador.encode(datos.password()));
        nuevo.setRol(Cliente.ROL_CLIENTE);
        return repositorio.save(nuevo);
    }

    /** Actualiza los datos del paciente. El rol no se puede cambiar desde aquí. */
    public Cliente actualizar(Long id, ClienteRequest datos) {
        Cliente existente = buscarPorId(id);
        String run = normalizarRun(datos.run());
        String correo = normalizarCorreo(datos.correo());
        if (!run.equals(existente.getRun()) && repositorio.existsByRun(run)) {
            throw new ConflictoException("Ya existe un cliente con el RUN " + run);
        }
        if (!correo.equalsIgnoreCase(existente.getCorreo()) && repositorio.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("Ya existe un cliente con el correo " + correo);
        }

        copiar(datos, existente, run, correo);
        if (datos.password() != null && !datos.password().isBlank()) {
            existente.setPassword(codificador.encode(datos.password()));
        }
        return repositorio.save(existente);
    }

    public void eliminar(Long id) {
        Cliente existente = buscarPorId(id);
        if (Cliente.ROL_ADMIN.equals(existente.getRol())) {
            throw new ReglaNegocioException("No se puede eliminar una cuenta de administrador");
        }
        repositorio.delete(existente);
    }

    private void copiar(ClienteRequest datos, Cliente destino, String run, String correo) {
        destino.setRun(run);
        destino.setNombre(datos.nombre().trim());
        destino.setCorreo(correo);
        destino.setRegion(datos.region().trim());
        destino.setComuna(datos.comuna().trim());
        destino.setObjetivo(datos.objetivo().trim());
    }

    private String normalizarRun(String run) {
        return run.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
