package mx.edu.utez.service_punto_de_venta.catalogo.dto;

public class CategoriaRespuestaDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean activo;

    public CategoriaRespuestaDTO(Long id, String nombre, String descripcion, Boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Boolean getActivo() {
        return activo;
    }
}