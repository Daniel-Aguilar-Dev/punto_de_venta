package mx.edu.utez.service_punto_de_venta.inventario.repository;
import mx.edu.utez.service_punto_de_venta.inventario.entity.MovimientoInventario;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario,Long>{List<MovimientoInventario> findByProductoIdOrderByFechaDesc(Long id);}
