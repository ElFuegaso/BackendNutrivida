package cl.nutrivida.nutrivida_backend.repository;

import cl.nutrivida.nutrivida_backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsByCodigo(String codigo);
}
