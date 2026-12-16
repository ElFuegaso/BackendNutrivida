package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.VentaRequest;
import cl.nutrivida.nutrivida_backend.exception.RecursoNoEncontradoException;
import cl.nutrivida.nutrivida_backend.exception.ReglaNegocioException;
import cl.nutrivida.nutrivida_backend.model.Venta;
import cl.nutrivida.nutrivida_backend.repository.ClienteRepository;
import cl.nutrivida.nutrivida_backend.repository.VentaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class VentaService {

    private static final String ESTADO_INICIAL = "PENDIENTE";

    private final VentaRepository repositorio;
    private final ClienteRepository clientes;

    public VentaService(VentaRepository repositorio, ClienteRepository clientes) {
        this.repositorio = repositorio;
        this.clientes = clientes;
    }

    @Transactional(readOnly = true)
    public List<Venta> obtenerTodas() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public List<Venta> obtenerDeCliente(Long clienteId) {
        return repositorio.findByClienteIdOrderByFechaDesc(clienteId);
    }

    @Transactional(readOnly = true)
    public Venta buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta", id));
    }

    public Venta crear(VentaRequest datos) {
        validarCliente(datos.clienteId());
        Venta nueva = new Venta();
        copiar(datos, nueva);
        return repositorio.save(nueva);
    }

    /** La fecha original de la venta no se modifica. */
    public Venta actualizar(Long id, VentaRequest datos) {
        Venta existente = buscarPorId(id);
        validarCliente(datos.clienteId());
        copiar(datos, existente);
        return repositorio.save(existente);
    }

    public void eliminar(Long id) {
        repositorio.delete(buscarPorId(id));
    }

    private void validarCliente(Long clienteId) {
        if (clienteId != null && !clientes.existsById(clienteId)) {
            throw new ReglaNegocioException("El cliente " + clienteId + " no existe");
        }
    }

    private void copiar(VentaRequest datos, Venta destino) {
        destino.setClienteId(datos.clienteId());
        destino.setTotal(datos.total());
        destino.setEstado(datos.estado() == null ? ESTADO_INICIAL : datos.estado());
        destino.setDetalle(datos.detalle());
    }
}
