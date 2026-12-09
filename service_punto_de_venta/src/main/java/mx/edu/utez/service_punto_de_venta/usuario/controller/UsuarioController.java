
package mx.edu.utez.service_punto_de_venta.usuario.controller;

import mx.edu.utez.service_punto_de_venta.usuario.dto.UsuarioActualizacionDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.UsuarioRegistroDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.UsuarioRespuestaDTO;
import mx.edu.utez.service_punto_de_venta.usuario.service.UsuarioService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:5173")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Register employee
    @PostMapping
    public ResponseEntity<UsuarioRespuestaDTO> register(
            @Valid @RequestBody UsuarioRegistroDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.register(dto));
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<UsuarioRespuestaDTO>> getAll() {

        return ResponseEntity.ok(usuarioService.getAll());
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespuestaDTO> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(usuarioService.getById(id));
    }

    // Update user
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespuestaDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizacionDTO dto) {

        return ResponseEntity.ok(usuarioService.update(id, dto));
    }

    // Change user status
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioRespuestaDTO> changeStatus(
            @PathVariable Long id,
            @RequestParam Boolean activo) {

        return ResponseEntity.ok(
                usuarioService.changeStatus(id, activo)
        );
    }
}
