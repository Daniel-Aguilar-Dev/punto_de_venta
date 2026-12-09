package mx.edu.utez.service_punto_de_venta.envases.controller;

import mx.edu.utez.service_punto_de_venta.envases.entity.*;
import mx.edu.utez.service_punto_de_venta.envases.service.EnvaseService;
import mx.edu.utez.service_punto_de_venta.usuario.repository.UsuarioRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;

@RestController @RequestMapping("/api/envases")
public class EnvaseController {
    private final EnvaseService service; private final UsuarioRepository usuarios;
    public EnvaseController(EnvaseService service,UsuarioRepository usuarios){this.service=service;this.usuarios=usuarios;}
    private Long userId(Principal p){return usuarios.findByUsername(p.getName()).orElseThrow().getId();}
    public static class Tipo{public String nombre;public String descripcion;}
    public static class Prestamo{public Map<Long,Integer> productos;public List<EnvaseSolicitado> envases;}
    public static class EnvaseSolicitado{public String nombre;public Integer cantidad;}
    public static class Devolucion{public Long detalleId;public int cantidad;}
    @PostMapping("/tipos")public ResponseEntity<TipoEnvase> tipo(@RequestBody Tipo d){return ResponseEntity.status(HttpStatus.CREATED).body(service.tipo(d.nombre,d.descripcion));}
    @GetMapping("/tipos")public List<TipoEnvase> tipos(){return service.tipos();}
    @PostMapping("/prestamos")public ResponseEntity<PrestamoEnvase> loan(@RequestBody Prestamo d,Principal p){return ResponseEntity.status(HttpStatus.CREATED).body(d.envases!=null?service.loanByName(userId(p),d.envases.stream().map(e->new EnvaseService.EnvaseItem(e.nombre,e.cantidad)).toList()):service.loan(userId(p),d.productos));}
    @GetMapping("/prestamos")public List<Map<String,Object>> loans(@RequestParam(defaultValue="false")boolean pendientes){return service.loans(pendientes);}
    @GetMapping("/prestamos/mias")public List<Map<String,Object>> myLoans(Principal p){return service.loansByUser(userId(p));}
    @PostMapping("/devoluciones")public DetallePrestamoEnvase devolver(@RequestBody Devolucion d){return service.returnBottles(d.detalleId,d.cantidad);}
}
