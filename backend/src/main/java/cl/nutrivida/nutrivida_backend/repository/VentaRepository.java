package cl.nutrivida.nutrivida_backend.repository;

import cl.nutrivida.nutrivida_backend.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findByClienteIdOrderByFechaDesc(Long clienteId);
}
