package mx.edu.utez.service_punto_de_venta.catalogo.dto;
import jakarta.validation.constraints.*;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.TipoVenta;
import java.math.BigDecimal;
public class ProductoDTO {
    @NotBlank @Size(max=120) private String nombre;
    @Size(max=80) private String codigoBarras;
    @NotNull @Positive private Long categoriaId;
    @Size(max=255) private String descripcion;
    @NotNull private TipoVenta tipoVenta;
    @NotBlank @Size(max=20) private String unidadMedida;
    @NotNull @PositiveOrZero private BigDecimal costoReferencia;
    @NotNull @PositiveOrZero private BigDecimal precioVenta;
    @NotNull @PositiveOrZero private BigDecimal existencia;
    @PositiveOrZero private BigDecimal stockMinimo=BigDecimal.ZERO;
    public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
    public String getCodigoBarras(){return codigoBarras;} public void setCodigoBarras(String v){codigoBarras=v;}
    public Long getCategoriaId(){return categoriaId;} public void setCategoriaId(Long v){categoriaId=v;}
    public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
    public TipoVenta getTipoVenta(){return tipoVenta;} public void setTipoVenta(TipoVenta v){tipoVenta=v;}
    public String getUnidadMedida(){return unidadMedida;} public void setUnidadMedida(String v){unidadMedida=v;}
    public BigDecimal getCostoReferencia(){return costoReferencia;} public void setCostoReferencia(BigDecimal v){costoReferencia=v;}
    public BigDecimal getPrecioVenta(){return precioVenta;} public void setPrecioVenta(BigDecimal v){precioVenta=v;}
    public BigDecimal getExistencia(){return existencia;} public void setExistencia(BigDecimal v){existencia=v;}
    public BigDecimal getStockMinimo(){return stockMinimo;} public void setStockMinimo(BigDecimal v){stockMinimo=v;}
}
