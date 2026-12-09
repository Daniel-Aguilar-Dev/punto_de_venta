package mx.edu.utez.service_punto_de_venta.catalogo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="producto")
public class Producto {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=120) private String nombre;
    @Column(unique=true,length=80) private String codigoBarras;
    @ManyToOne(optional=false) @JoinColumn(name="categoria_id") private Categoria categoria;
    @Column(length=255) private String descripcion;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private TipoVenta tipoVenta;
    @Column(nullable=false,length=20) private String unidadMedida;
    @Column(nullable=false,precision=12,scale=3) private BigDecimal costoReferencia=BigDecimal.ZERO;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal precioVenta;
    @Column(nullable=false,precision=12,scale=3) private BigDecimal existencia=BigDecimal.ZERO;
    @Column(nullable=false,precision=12,scale=3) private BigDecimal stockMinimo=BigDecimal.ZERO;
    @Column(nullable=false) private boolean activo=true;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
    public String getCodigoBarras(){return codigoBarras;} public void setCodigoBarras(String v){codigoBarras=v;}
    public Categoria getCategoria(){return categoria;} public void setCategoria(Categoria v){categoria=v;}
    public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
    public TipoVenta getTipoVenta(){return tipoVenta;} public void setTipoVenta(TipoVenta v){tipoVenta=v;}
    public String getUnidadMedida(){return unidadMedida;} public void setUnidadMedida(String v){unidadMedida=v;}
    public BigDecimal getCostoReferencia(){return costoReferencia;} public void setCostoReferencia(BigDecimal v){costoReferencia=v;}
    public BigDecimal getPrecioVenta(){return precioVenta;} public void setPrecioVenta(BigDecimal v){precioVenta=v;}
    public BigDecimal getExistencia(){return existencia;} public void setExistencia(BigDecimal v){existencia=v;}
    public BigDecimal getStockMinimo(){return stockMinimo;} public void setStockMinimo(BigDecimal v){stockMinimo=v;}
    public boolean isActivo(){return activo;} public void setActivo(boolean v){activo=v;}
}
