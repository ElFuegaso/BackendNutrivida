package cl.nutrivida.nutrivida_backend.util;

import cl.nutrivida.nutrivida_backend.dto.ClienteRequest;
import cl.nutrivida.nutrivida_backend.dto.ProductoRequest;
import cl.nutrivida.nutrivida_backend.dto.VentaRequest;
import cl.nutrivida.nutrivida_backend.model.Cliente;
import cl.nutrivida.nutrivida_backend.model.Producto;
import cl.nutrivida.nutrivida_backend.model.Venta;
import net.datafaker.Faker;

import java.util.Locale;

/** Datos falsos generados con DataFaker para los tests. */
public final class DatosDePrueba {

    private static final Faker FAKER = new Faker(Locale.of("es"));

    private DatosDePrueba() {
    }

    public static ProductoRequest productoRequest() {
        return new ProductoRequest(
                "SRV-" + FAKER.number().digits(3),
                FAKER.commerce().productName(),
                FAKER.lorem().sentence(),
                FAKER.commerce().department(),
                FAKER.number().numberBetween(5000, 60000),
                FAKER.number().numberBetween(0, 50),
                "servicio1");
    }

    public static Producto producto(Long id) {
        Producto p = new Producto();
        p.setId(id);
        p.setCodigo("SRV-" + FAKER.number().digits(3));
        p.setNombre(FAKER.commerce().productName());
        p.setDescripcion(FAKER.lorem().sentence());
        p.setCategoria(FAKER.commerce().department());
        p.setPrecio(FAKER.number().numberBetween(5000, 60000));
        p.setStock(FAKER.number().numberBetween(0, 50));
        p.setImagen("servicio1");
        return p;
    }

    public static ClienteRequest clienteRequest(String password) {
        return new ClienteRequest(
                FAKER.number().digits(8) + "5",
                FAKER.name().fullName(),
                FAKER.internet().emailAddress(),
                password,
                "Región de La Araucanía",
                FAKER.address().city(),
                "Control de peso");
    }

    public static Cliente cliente(Long id, String passwordGuardada) {
        Cliente c = new Cliente();
        c.setId(id);
        c.setRun(FAKER.number().digits(8) + "5");
        c.setNombre(FAKER.name().fullName());
        c.setCorreo(FAKER.internet().emailAddress().toLowerCase());
        c.setPassword(passwordGuardada);
        c.setRegion("Región de La Araucanía");
        c.setComuna(FAKER.address().city());
        c.setObjetivo("Control de peso");
        c.setRol(Cliente.ROL_CLIENTE);
        return c;
    }

    public static VentaRequest ventaRequest(Long clienteId, String estado) {
        return new VentaRequest(clienteId, FAKER.number().numberBetween(10000, 200000), estado, "[]");
    }

    public static Venta venta(Long id) {
        Venta v = new Venta();
        v.setId(id);
        v.setFecha(java.time.LocalDateTime.of(2026, 1, 15, 10, 30));
        v.setClienteId(1L);
        v.setTotal(50000);
        v.setEstado("PENDIENTE");
        v.setDetalle("[]");
        return v;
    }
}
