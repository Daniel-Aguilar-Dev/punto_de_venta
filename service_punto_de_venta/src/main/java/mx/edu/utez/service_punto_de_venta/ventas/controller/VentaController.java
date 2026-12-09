package mx.edu.utez.service_punto_de_venta.ventas.controller;

import jakarta.validation.Valid;
import mx.edu.utez.service_punto_de_venta.usuario.repository.UsuarioRepository;
import mx.edu.utez.service_punto_de_venta.caja.service.CajaService;
import mx.edu.utez.service_punto_de_venta.ventas.dto.VentaDTO;
import mx.edu.utez.service_punto_de_venta.ventas.entity.Venta;
import mx.edu.utez.service_punto_de_venta.ventas.service.VentaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {
    private final VentaService service;
    private final UsuarioRepository usuarios;
    private final CajaService cajaService;
    public VentaController(VentaService service, UsuarioRepository usuarios, CajaService cajaService) { this.service = service; this.usuarios = usuarios; this.cajaService = cajaService; }
    @PostMapping public ResponseEntity<Venta> create(@Valid @RequestBody VentaDTO dto, Principal principal) {
        Long usuarioId = usuarios.findByUsername(principal.getName()).orElseThrow().getId();
        cajaService.current(usuarioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto, usuarioId));
    }
    @GetMapping public List<Venta> all() { return service.all(); }
    @GetMapping("/mias") public List<Venta> mine(Principal principal) { Long usuarioId=usuarios.findByUsername(principal.getName()).orElseThrow().getId(); return service.byUser(usuarioId); }
    @GetMapping("/mias/{id}") public Map<String,Object> myDetail(@PathVariable Long id,Principal principal) { Long usuarioId=usuarios.findByUsername(principal.getName()).orElseThrow().getId(); return service.detailForUser(id,usuarioId); }
    @GetMapping("/{id}") public Map<String,Object> detail(@PathVariable Long id) { return service.detail(id); }
}
