package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.VentaRequest;
import cl.nutrivida.nutrivida_backend.exception.RecursoNoEncontradoException;
import cl.nutrivida.nutrivida_backend.exception.ReglaNegocioException;
import cl.nutrivida.nutrivida_backend.model.Venta;
import cl.nutrivida.nutrivida_backend.repository.ClienteRepository;
import cl.nutrivida.nutrivida_backend.repository.VentaRepository;
import cl.nutrivida.nutrivida_backend.util.DatosDePrueba;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository repositorio;

    @Mock
    private ClienteRepository clientes;

    @InjectMocks
    private VentaService servicio;

    @Test
    void crear_sinEstado_quedaPendiente() {
        VentaRequest datos = DatosDePrueba.ventaRequest(1L, null);
        when(clientes.existsById(1L)).thenReturn(true);
        when(repositorio.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta creada = servicio.crear(datos);

        assertEquals("PENDIENTE", creada.getEstado());
        assertEquals(datos.total(), creada.getTotal());
    }

    @Test
    void crear_sinCliente_esPermitida() {
        when(repositorio.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta creada = servicio.crear(DatosDePrueba.ventaRequest(null, "CONFIRMADA"));

        assertNull(creada.getClienteId());
        assertEquals("CONFIRMADA", creada.getEstado());
    }

    @Test
    void crear_clienteInexistente_lanzaReglaDeNegocio() {
        when(clientes.existsById(77L)).thenReturn(false);

        assertThrows(ReglaNegocioException.class, () -> servicio.crear(DatosDePrueba.ventaRequest(77L, null)));
        verify(repositorio, never()).save(any());
    }

    @Test
    void actualizar_noToca_laFechaOriginal() {
        Venta existente = DatosDePrueba.venta(5L);
        LocalDateTime fechaOriginal = existente.getFecha();
        when(repositorio.findById(5L)).thenReturn(Optional.of(existente));
        when(clientes.existsById(1L)).thenReturn(true);
        when(repositorio.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta resultado = servicio.actualizar(5L, DatosDePrueba.ventaRequest(1L, "CANCELADA"));

        assertEquals("CANCELADA", resultado.getEstado());
        assertEquals(fechaOriginal, resultado.getFecha());
    }

    @Test
    void buscarPorId_inexistente_lanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
    }

    @Test
    void eliminar_existente_loElimina() {
        Venta existente = DatosDePrueba.venta(5L);
        when(repositorio.findById(5L)).thenReturn(Optional.of(existente));

        servicio.eliminar(5L);

        verify(repositorio).delete(existente);
    }
}
