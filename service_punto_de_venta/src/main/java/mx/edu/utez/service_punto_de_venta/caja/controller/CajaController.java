package mx.edu.utez.service_punto_de_venta.caja.controller;

import mx.edu.utez.service_punto_de_venta.caja.entity.*;
import mx.edu.utez.service_punto_de_venta.caja.service.CajaService;
import mx.edu.utez.service_punto_de_venta.usuario.repository.UsuarioRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@RestController @RequestMapping("/api/caja")
public class CajaController {
    private final CajaService service; private final UsuarioRepository usuarios;
    public CajaController(CajaService service, UsuarioRepository usuarios) { this.service=service; this.usuarios=usuarios; }
    private Long userId(Principal p) { return usuarios.findByUsername(p.getName()).orElseThrow().getId(); }
    public static class Open { public BigDecimal fondoInicial; }
    public static class Move { public String tipo; public BigDecimal monto; public String motivo; }
    public static class Close { public BigDecimal efectivoContado; }
    @PostMapping("/abrir") public ResponseEntity<SesionCaja> open(@RequestBody Open d, Principal p) { return ResponseEntity.status(HttpStatus.CREATED).body(service.open(userId(p),d.fondoInicial)); }
    @GetMapping("/actual") public ResponseEntity<SesionCaja> current(Principal p) {
        return service.current(userId(p)).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
    @PostMapping("/movimientos") public MovimientoCaja movement(@RequestBody Move d, Principal p) { return service.movement(userId(p),d.tipo,d.monto,d.motivo); }
    @PostMapping("/cortes") public SesionCaja close(@RequestBody Close d, Principal p) { return service.close(userId(p),d.efectivoContado); }
    @GetMapping("/cortes") public List<SesionCaja> history() { return service.history(); }
    @GetMapping("/cortes/mios") public List<SesionCaja> myHistory(Principal p) { return service.historyByUser(userId(p)); }
}
