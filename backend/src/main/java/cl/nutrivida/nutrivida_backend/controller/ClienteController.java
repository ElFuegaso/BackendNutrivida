package cl.nutrivida.nutrivida_backend.controller;

import cl.nutrivida.nutrivida_backend.dto.ClienteRequest;
import cl.nutrivida.nutrivida_backend.dto.ClienteResponse;
import cl.nutrivida.nutrivida_backend.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Pacientes de NutriVida (el registro es público, el resto solo ADMIN)")
public class ClienteController {

    private final ClienteService servicio;

    public ClienteController(ClienteService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar clientes (ADMIN)")
    @GetMapping
    public List<ClienteResponse> obtenerTodos() {
        return servicio.obtenerTodos().stream().map(ClienteResponse::desde).toList();
    }

    @Operation(summary = "Buscar un cliente por id (ADMIN)")
    @GetMapping("/{id}")
    public ClienteResponse buscarPorId(@PathVariable Long id) {
        return ClienteResponse.desde(servicio.buscarPorId(id));
    }

    @Operation(summary = "Registrar un cliente (público)")
    @PostMapping
    public ResponseEntity<ClienteResponse> registrar(@Valid @RequestBody ClienteRequest datos) {
        ClienteResponse creado = ClienteResponse.desde(servicio.registrar(datos));
        var ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @Operation(summary = "Actualizar un cliente (ADMIN)")
    @PutMapping("/{id}")
    public ClienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest datos) {
        return ClienteResponse.desde(servicio.actualizar(id, datos));
    }

    @Operation(summary = "Eliminar un cliente (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
