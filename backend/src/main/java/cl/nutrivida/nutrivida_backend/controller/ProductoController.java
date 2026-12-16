package cl.nutrivida.nutrivida_backend.controller;

import cl.nutrivida.nutrivida_backend.dto.ProductoRequest;
import cl.nutrivida.nutrivida_backend.model.Producto;
import cl.nutrivida.nutrivida_backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catálogo de servicios (lectura pública, edición solo ADMIN)")
public class ProductoController {

    private final ProductoService servicio;

    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Listar el catálogo")
    @GetMapping
    public List<Producto> obtenerTodos() {
        return servicio.obtenerTodos();
    }

    @Operation(summary = "Buscar un servicio por id")
    @GetMapping("/{id}")
    public Producto buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id);
    }

    @Operation(summary = "Crear un servicio (ADMIN)")
    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoRequest datos) {
        Producto creado = servicio.crear(datos);
        return ResponseEntity.created(ubicacion(creado.getId())).body(creado);
    }

    @Operation(summary = "Actualizar un servicio (ADMIN)")
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar un servicio (ADMIN)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private URI ubicacion(Long id) {
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }
}
