package mx.edu.utez.service_punto_de_venta.usuario.dto;

import java.time.LocalDateTime;

public class UsuarioRespuestaDTO {

    private Long id;
    private String nombre;
    private String username;
    private String rol;
    private Boolean activo;
    private LocalDateTime fechaCreacion;

    public UsuarioRespuestaDTO() {
    }

    public UsuarioRespuestaDTO(Long id, String nombre, String username,
                               String rol, Boolean activo,
                               LocalDateTime fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.username = username;
        this.rol = rol;
        this.activo = activo;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getUsername() {
        return username;
    }

    public String getRol() {
        return rol;
    }

    public Boolean getActivo() {
        return activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
