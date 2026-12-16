package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.ClienteRequest;
import cl.nutrivida.nutrivida_backend.exception.ConflictoException;
import cl.nutrivida.nutrivida_backend.exception.RecursoNoEncontradoException;
import cl.nutrivida.nutrivida_backend.exception.ReglaNegocioException;
import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.repository.ClienteRepository;
import cl.nutrivida.nutrivida_backend.util.DatosDePrueba;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repositorio;

    @Mock
    private PasswordEncoder codificador;

    @InjectMocks
    private ClienteService servicio;

    @Test
    void registrar_datosValidos_cifraLaClaveYAsignaRolCliente() {
        ClienteRequest datos = DatosDePrueba.clienteRequest("1234");
        when(repositorio.existsByRun(anyString())).thenReturn(false);
        when(repositorio.existsByCorreoIgnoreCase(anyString())).thenReturn(false);
        when(codificador.encode("1234")).thenReturn("$2a$hash");
        when(repositorio.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente creado = servicio.registrar(datos);

        assertEquals("$2a$hash", creado.getPassword());
        assertEquals(Cliente.ROL_CLIENTE, creado.getRol());
        assertEquals(datos.correo().toLowerCase(), creado.getCorreo());
    }

    @Test
    void registrar_sinClave_lanzaReglaDeNegocio() {
        ClienteRequest datos = DatosDePrueba.clienteRequest(null);

        assertThrows(ReglaNegocioException.class, () -> servicio.registrar(datos));
        verify(repositorio, never()).save(any());
    }

    @Test
    void registrar_runRepetido_lanzaConflicto() {
        ClienteRequest datos = DatosDePrueba.clienteRequest("1234");
        when(repositorio.existsByRun(anyString())).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.registrar(datos));
        verify(repositorio, never()).save(any());
    }

    @Test
    void registrar_correoRepetido_lanzaConflicto() {
        ClienteRequest datos = DatosDePrueba.clienteRequest("1234");
        when(repositorio.existsByRun(anyString())).thenReturn(false);
        when(repositorio.existsByCorreoIgnoreCase(anyString())).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.registrar(datos));
        verify(repositorio, never()).save(any());
    }

    @Test
    void actualizar_sinClaveNueva_conservaLaActual() {
        Cliente existente = DatosDePrueba.cliente(1L, "$2a$claveActual");
        ClienteRequest datos = new ClienteRequest(existente.getRun(), "Nombre Nuevo", existente.getCorreo(),
                null, "Región X", "Comuna X", "Otro objetivo");
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente resultado = servicio.actualizar(1L, datos);

        assertEquals("$2a$claveActual", resultado.getPassword());
        assertEquals("Nombre Nuevo", resultado.getNombre());
        verify(codificador, never()).encode(any());
    }

    @Test
    void actualizar_conClaveNueva_laCifra() {
        Cliente existente = DatosDePrueba.cliente(1L, "$2a$claveActual");
        ClienteRequest datos = new ClienteRequest(existente.getRun(), existente.getNombre(), existente.getCorreo(),
                "nueva1234", existente.getRegion(), existente.getComuna(), existente.getObjetivo());
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(codificador.encode("nueva1234")).thenReturn("$2a$claveNueva");
        when(repositorio.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("$2a$claveNueva", servicio.actualizar(1L, datos).getPassword());
    }

    @Test
    void actualizar_correoDeOtroCliente_lanzaConflicto() {
        Cliente existente = DatosDePrueba.cliente(1L, "$2a$x");
        ClienteRequest datos = new ClienteRequest(existente.getRun(), existente.getNombre(), "otro@correo.cl",
                null, existente.getRegion(), existente.getComuna(), existente.getObjetivo());
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.existsByCorreoIgnoreCase("otro@correo.cl")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.actualizar(1L, datos));
        verify(repositorio, never()).save(any());
    }

    @Test
    void buscarPorId_inexistente_lanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
    }

    @Test
    void eliminar_existente_loElimina() {
        Cliente existente = DatosDePrueba.cliente(1L, "$2a$x");
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        servicio.eliminar(1L);

        verify(repositorio).delete(existente);
    }

    @Test
    void eliminar_administrador_lanzaReglaNegocioYNoElimina() {
        Cliente admin = DatosDePrueba.cliente(2L, "$2a$x");
        admin.setRol(Cliente.ROL_ADMIN);
        when(repositorio.findById(2L)).thenReturn(Optional.of(admin));

        assertThrows(ReglaNegocioException.class, () -> servicio.eliminar(2L));

        verify(repositorio, never()).delete(any());
    }
}
