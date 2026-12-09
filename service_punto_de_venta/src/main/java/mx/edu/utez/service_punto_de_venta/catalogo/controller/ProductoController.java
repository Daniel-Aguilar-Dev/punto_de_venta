package mx.edu.utez.service_punto_de_venta.catalogo.controller;
import jakarta.validation.Valid;
import mx.edu.utez.service_punto_de_venta.catalogo.dto.ProductoDTO;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.Producto;
import mx.edu.utez.service_punto_de_venta.catalogo.service.ProductoService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/productos") @CrossOrigin(origins="http://localhost:5173")
public class ProductoController {
    private final ProductoService service;public ProductoController(ProductoService s){service=s;}
    @PostMapping public ResponseEntity<Producto> create(@Valid @RequestBody ProductoDTO d){return ResponseEntity.status(HttpStatus.CREATED).body(service.save(null,d));}
    @GetMapping public List<Producto> all(@RequestParam(required=false) String nombre){return service.all(nombre);}
    @GetMapping("/{id}") public Producto one(@PathVariable Long id){return service.one(id);}
    @GetMapping("/barcode/{codigo}") public Producto barcode(@PathVariable String codigo){return service.oneByBarcode(codigo);}
    @PutMapping("/{id}") public Producto update(@PathVariable Long id,@Valid @RequestBody ProductoDTO d){return service.save(id,d);}
    @PatchMapping("/{id}/estado") public Producto status(@PathVariable Long id,@RequestParam boolean activo){return service.status(id,activo);}
}
