package mx.edu.utez.service_punto_de_venta.catalogo.service;
import mx.edu.utez.service_punto_de_venta.catalogo.dto.ProductoDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.*;
import mx.edu.utez.service_punto_de_venta.catalogo.repository.*;
import mx.edu.utez.service_punto_de_venta.inventario.entity.MovimientoInventario;
import mx.edu.utez.service_punto_de_venta.inventario.repository.MovimientoInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service @Transactional
public class ProductoService {
    private final ProductoRepository productos; private final CategoriaRepository categorias; private final MovimientoInventarioRepository movimientos;
    public ProductoService(ProductoRepository productos,CategoriaRepository categorias,MovimientoInventarioRepository movimientos){this.productos=productos;this.categorias=categorias;this.movimientos=movimientos;}
    public Producto save(Long id,ProductoDTO d){
        if(d.getCodigoBarras()!=null&&!d.getCodigoBarras().isBlank()) productos.findByCodigoBarras(d.getCodigoBarras()).ifPresent(p->{if(!Objects.equals(p.getId(),id))throw new IllegalStateException("Código de barras duplicado");});
        Categoria c=categorias.findById(d.getCategoriaId()).orElseThrow(()->new IllegalArgumentException("Categoría no encontrada"));
        if(!c.isActivo())throw new IllegalStateException("La categoría está inactiva");
        Producto p=id==null?new Producto():productos.findById(id).orElseThrow(()->new IllegalArgumentException("Producto no encontrado"));
        p.setNombre(d.getNombre().trim());p.setCodigoBarras(d.getCodigoBarras());p.setCategoria(c);p.setDescripcion(d.getDescripcion());p.setTipoVenta(d.getTipoVenta());p.setUnidadMedida(d.getUnidadMedida());p.setCostoReferencia(d.getCostoReferencia());p.setPrecioVenta(d.getPrecioVenta());p.setStockMinimo(d.getStockMinimo()==null?java.math.BigDecimal.ZERO:d.getStockMinimo());if(id==null)p.setExistencia(d.getExistencia());
        p=productos.save(p);
        if(id==null&&p.getExistencia().signum()>0){MovimientoInventario m=new MovimientoInventario();m.setProducto(p);m.setTipo("INICIAL");m.setCantidad(p.getExistencia());m.setExistenciaResultante(p.getExistencia());m.setMotivo("Existencia inicial al registrar producto");movimientos.save(m);}
        return p;
    }
    @Transactional(readOnly=true) public List<Producto> all(String q){return q==null?productos.findAll():productos.findByNombreContainingIgnoreCase(q);}
    @Transactional(readOnly=true) public Producto one(Long id){return productos.findById(id).orElseThrow(()->new IllegalArgumentException("Producto no encontrado"));}
    @Transactional(readOnly=true) public Producto oneByBarcode(String codigo){return productos.findByCodigoBarras(codigo).orElseThrow(()->new IllegalArgumentException("Producto no encontrado"));}
    public Producto status(Long id,boolean activo){Producto p=one(id);p.setActivo(activo);return p;}
}
