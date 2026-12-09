package mx.edu.utez.service_punto_de_venta.usuario.controller;

import jakarta.validation.Valid;
import mx.edu.utez.service_punto_de_venta.usuario.dto.LoginDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.RefreshTokenDTO;
import mx.edu.utez.service_punto_de_venta.usuario.dto.TokensDTO;
import mx.edu.utez.service_punto_de_venta.usuario.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login") public TokensDTO login(@Valid @RequestBody LoginDTO dto) { return authService.login(dto); }
    @PostMapping("/refresh") public TokensDTO refresh(@Valid @RequestBody RefreshTokenDTO dto) { return authService.refresh(dto); }
    @PostMapping("/logout") public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenDTO dto) {
        authService.logout(dto); return ResponseEntity.noContent().build();
    }
}
