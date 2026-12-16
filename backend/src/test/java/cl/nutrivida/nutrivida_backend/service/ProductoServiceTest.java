package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.ProductoRequest;
import cl.nutrivida.nutrivida_backend.exception.ConflictoException;
import cl.nutrivida.nutrivida_backend.exception.RecursoNoEncontradoException;
import cl.nutrivida.nutrivida_backend.model.Producto;
import cl.nutrivida.nutrivida_backend.repository.ProductoRepository;
import cl.nutrivida.nutrivida_backend.util.DatosDePrueba;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repositorio;

    @InjectMocks
    private ProductoService servicio;

    @Test
    void obtenerTodos_devuelveLoQueTraeElRepositorio() {
        when(repositorio.findAll()).thenReturn(List.of(DatosDePrueba.producto(1L), DatosDePrueba.producto(2L)));

        assertEquals(2, servicio.obtenerTodos().size());
    }

    @Test
    void buscarPorId_existente_devuelveElProducto() {
        Producto producto = DatosDePrueba.producto(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(producto));

        assertSame(producto, servicio.buscarPorId(1L));
    }

    @Test
    void buscarPorId_inexistente_lanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.buscarPorId(99L));
    }

    @Test
    void crear_codigoLibre_guardaConLosDatosRecibidos() {
        ProductoRequest datos = DatosDePrueba.productoRequest();
        when(repositorio.existsByCodigo(datos.codigo())).thenReturn(false);
        when(repositorio.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto creado = servicio.crear(datos);

        assertEquals(datos.codigo(), creado.getCodigo());
        assertEquals(datos.precio(), creado.getPrecio());
        assertEquals(datos.stock(), creado.getStock());
    }

    @Test
    void crear_codigoRepetido_lanzaConflictoYNoGuarda() {
        ProductoRequest datos = DatosDePrueba.productoRequest();
        when(repositorio.existsByCodigo(datos.codigo())).thenReturn(true);

        assertThrows(ConflictoException.class, () -> servicio.crear(datos));
        verify(repositorio, never()).save(any());
    }

    @Test
    void actualizar_existente_cambiaLosCamposYConservaElId() {
        Producto existente = DatosDePrueba.producto(1L);
        ProductoRequest datos = new ProductoRequest("SRV-NUEVO", "Plan nuevo", "Descripción nueva", "Categoría", 12000, 7, "servicio2");
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.existsByCodigo("SRV-NUEVO")).thenReturn(false);
        when(repositorio.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = servicio.actualizar(1L, datos);

        assertEquals(1L, resultado.getId());
        assertEquals(datos.nombre(), resultado.getNombre());
        assertEquals(datos.precio(), resultado.getPrecio());
    }

    @Test
    void actualizar_conMismoCodigo_noConsultaDuplicados() {
        Producto existente = DatosDePrueba.producto(1L);
        ProductoRequest datos = new ProductoRequest(existente.getCodigo(), "Nuevo nombre", "Desc", "Cat", 1000, 5, null);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        servicio.actualizar(1L, datos);

        verify(repositorio, never()).existsByCodigo(any());
    }

    @Test
    void actualizar_inexistente_lanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.actualizar(99L, DatosDePrueba.productoRequest()));
        verify(repositorio, never()).save(any());
    }

    @Test
    void eliminar_existente_loElimina() {
        Producto existente = DatosDePrueba.producto(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        servicio.eliminar(1L);

        verify(repositorio).delete(existente);
    }

    @Test
    void eliminar_inexistente_lanzaNoEncontrado() {
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.eliminar(99L));
        verify(repositorio, never()).delete(any());
    }
}
