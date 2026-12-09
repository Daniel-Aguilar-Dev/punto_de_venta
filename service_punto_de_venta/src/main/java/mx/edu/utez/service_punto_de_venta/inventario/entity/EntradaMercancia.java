package mx.edu.utez.service_punto_de_venta.inventario.entity;
import jakarta.persistence.*;import mx.edu.utez.service_punto_de_venta.usuario.entity.Usuario;import java.time.LocalDateTime;
@Entity @Table(name="entrada_mercancia") public class EntradaMercancia{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@ManyToOne(optional=false)private Usuario usuario;@Column(nullable=false)private LocalDateTime fecha=LocalDateTime.now();@Column(nullable=false)private boolean confirmada=false;
 public Long getId(){return id;}public Usuario getUsuario(){return usuario;}public void setUsuario(Usuario v){usuario=v;}public LocalDateTime getFecha(){return fecha;}public boolean isConfirmada(){return confirmada;}public void setConfirmada(boolean v){confirmada=v;}
}
