package mx.edu.utez.service_punto_de_venta.inventario.controller;
import jakarta.validation.Valid;import mx.edu.utez.service_punto_de_venta.catalogo.entity.Producto;import mx.edu.utez.service_punto_de_venta.inventario.dto.AjusteInventarioDTO;import mx.edu.utez.service_punto_de_venta.inventario.entity.MovimientoInventario;import mx.edu.utez.service_punto_de_venta.inventario.service.InventarioService;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/inventario") public class InventarioController{
 private final InventarioService service;public InventarioController(InventarioService s){service=s;}
 @GetMapping public List<Producto> stock(){return service.stock();}
 @GetMapping("/movimientos")public List<MovimientoInventario> history(@RequestParam(required=false)Long productoId){return service.history(productoId);}
 @PostMapping("/ajustes")public MovimientoInventario adjust(@Valid @RequestBody AjusteInventarioDTO d){return service.adjust(d);}
}
