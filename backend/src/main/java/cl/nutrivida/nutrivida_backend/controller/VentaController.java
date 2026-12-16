package cl.nutrivida.nutrivida_backend.controller;

import cl.nutrivida.nutrivida_backend.dto.VentaRequest;
import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.model.Venta;
import cl.nutrivida.nutrivida_backend.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Solicitudes de reserva generadas desde el carrito")
public class VentaController {

    private final VentaService servicio;

    public VentaController(VentaService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar todas las ventas (ADMIN)")
    @GetMapping
    public List<Venta> obtenerTodas() {
        return servicio.obtenerTodas();
    }

    @Operation(summary = "Listar las ventas del usuario autenticado")
    @GetMapping("/mias")
    public List<Venta> misVentas(Authentication autenticacion) {
        return servicio.obtenerDeCliente(Long.valueOf(autenticacion.getName()));
    }

    @Operation(summary = "Buscar una venta por id (ADMIN)")
    @GetMapping("/{id}")
    public Venta buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @Operation(summary = "Registrar una venta (usuario autenticado)",
            description = "Si quien llama es un paciente, la venta queda siempre a su nombre y en estado PENDIENTE, aunque envíe otro clienteId o estado.")
    @PostMapping
    public ResponseEntity<Venta> crear(@Valid @RequestBody VentaRequest datos, Authentication autenticacion) {
        VentaRequest aGuardar = datos;
        if (!esAdmin(autenticacion)) {
            aGuardar = new VentaRequest(Long.valueOf(autenticacion.getName()),
                    datos.total(), "PENDIENTE", datos.detalle());
        }
        Venta creada = servicio.crear(aGuardar);
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creada.getId()).toUri();
        return ResponseEntity.created(ubicacion).body(creada);
    }

    @Operation(summary = "Actualizar una venta (ADMIN)")
    @PutMapping("/{id}")
    public Venta actualizar(@PathVariable Long id, @Valid @RequestBody VentaRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar una venta (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private boolean esAdmin(Authentication autenticacion) {
        return autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + Cliente.ROL_ADMIN));
    }
}
