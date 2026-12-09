package mx.edu.utez.service_punto_de_venta.inventario.entity;
import jakarta.persistence.*;import mx.edu.utez.service_punto_de_venta.catalogo.entity.Producto;import java.math.BigDecimal;import java.time.LocalDateTime;
@Entity @Table(name="movimiento_inventario")
public class MovimientoInventario {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Producto producto;
 @Column(nullable=false,length=20) private String tipo;
 @Column(nullable=false,precision=12,scale=3) private BigDecimal cantidad;
 @Column(nullable=false,precision=12,scale=3) private BigDecimal existenciaResultante;
 @Column(nullable=false,length=255) private String motivo;
 @Column(nullable=false) private LocalDateTime fecha=LocalDateTime.now();
 public Long getId(){return id;}public Producto getProducto(){return producto;}public void setProducto(Producto v){producto=v;}public String getTipo(){return tipo;}public void setTipo(String v){tipo=v;}public BigDecimal getCantidad(){return cantidad;}public void setCantidad(BigDecimal v){cantidad=v;}public BigDecimal getExistenciaResultante(){return existenciaResultante;}public void setExistenciaResultante(BigDecimal v){existenciaResultante=v;}public String getMotivo(){return motivo;}public void setMotivo(String v){motivo=v;}public LocalDateTime getFecha(){return fecha;}
}
