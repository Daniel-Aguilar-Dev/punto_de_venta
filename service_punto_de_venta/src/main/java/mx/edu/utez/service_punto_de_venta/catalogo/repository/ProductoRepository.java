package mx.edu.utez.service_punto_de_venta.catalogo.repository;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ProductoRepository extends JpaRepository<Producto,Long> {
    boolean existsByCodigoBarras(String codigoBarras);
    Optional<Producto> findByCodigoBarras(String codigoBarras);
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
