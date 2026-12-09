package mx.edu.utez.service_punto_de_venta.inventario.dto;
import jakarta.validation.constraints.*;import java.math.BigDecimal;
public class AjusteInventarioDTO{@NotNull @Positive private Long productoId;@NotNull private BigDecimal cantidad;@NotBlank @Size(max=255)private String motivo;public Long getProductoId(){return productoId;}public void setProductoId(Long v){productoId=v;}public BigDecimal getCantidad(){return cantidad;}public void setCantidad(BigDecimal v){cantidad=v;}public String getMotivo(){return motivo;}public void setMotivo(String v){motivo=v;}}
