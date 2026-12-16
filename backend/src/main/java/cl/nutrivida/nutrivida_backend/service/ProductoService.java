package cl.nutrivida.nutrivida_backend.service;

import cl.nutrivida.nutrivida_backend.dto.ProductoRequest;
import cl.nutrivida.nutrivida_backend.exception.ConflictoException;
import cl.nutrivida.nutrivida_backend.exception.RecursoNoEncontradoException;
import cl.nutrivida.nutrivida_backend.model.Producto;
import cl.nutrivida.nutrivida_backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository repositorio;

    public ProductoService(ProductoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Producto> obtenerTodos() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Producto buscarPorId(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }

    public Producto crear(ProductoRequest datos) {
        String codigo = datos.codigo().trim();
        if (repositorio.existsByCodigo(codigo)) {
            throw new ConflictoException("Ya existe un servicio con el código " + codigo);
        }
        Producto nuevo = new Producto();
        copiar(datos, nuevo);
        return repositorio.save(nuevo);
    }

    public Producto actualizar(Long id, ProductoRequest datos) {
        Producto existente = buscarPorId(id);
        String codigo = datos.codigo().trim();
        if (!codigo.equals(existente.getCodigo()) && repositorio.existsByCodigo(codigo)) {
            throw new ConflictoException("Ya existe un servicio con el código " + codigo);
        }
        copiar(datos, existente);
        return repositorio.save(existente);
    }

    public void eliminar(Long id) {
        Producto existente = buscarPorId(id);
        repositorio.delete(existente);
    }

    private void copiar(ProductoRequest datos, Producto destino) {
        destino.setCodigo(datos.codigo().trim());
        destino.setNombre(datos.nombre().trim());
        destino.setDescripcion(datos.descripcion().trim());
        destino.setCategoria(datos.categoria().trim());
        destino.setPrecio(datos.precio());
        destino.setStock(datos.stock());
        destino.setImagen(datos.imagen());
    }
}
