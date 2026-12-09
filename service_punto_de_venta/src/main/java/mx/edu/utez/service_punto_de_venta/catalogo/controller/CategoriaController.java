package mx.edu.utez.service_punto_de_venta.catalogo.controller;

import jakarta.validation.Valid;
import mx.edu.utez.service_punto_de_venta.catalogo.dto.CategoriaActualizacionDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.dto.CategoriaRegistroDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.dto.CategoriaRespuestaDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.service.CategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "http://localhost:5173")
public class CategoriaController {
    private final CategoriaService service;
    public CategoriaController(CategoriaService service) { this.service = service; }

    @PostMapping public ResponseEntity<CategoriaRespuestaDTO> register(@Valid @RequestBody CategoriaRegistroDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(dto));
    }
    @GetMapping public List<CategoriaRespuestaDTO> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public CategoriaRespuestaDTO getById(@PathVariable Long id) { return service.getById(id); }
    @PutMapping("/{id}") public CategoriaRespuestaDTO update(@PathVariable Long id, @Valid @RequestBody CategoriaActualizacionDTO dto) {
        return service.update(id, dto);
    }
    @PatchMapping("/{id}/estado") public CategoriaRespuestaDTO changeStatus(@PathVariable Long id, @RequestParam Boolean activo) {
        return service.changeStatus(id, activo);
    }
}
