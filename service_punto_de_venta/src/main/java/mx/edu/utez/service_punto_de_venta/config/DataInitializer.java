package mx.edu.utez.service_punto_de_venta.config;

import mx.edu.utez.service_punto_de_venta.usuario.entity.Rol;
import mx.edu.utez.service_punto_de_venta.usuario.entity.Usuario;
import mx.edu.utez.service_punto_de_venta.usuario.repository.RolRepository;
import mx.edu.utez.service_punto_de_venta.usuario.repository.UsuarioRepository;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.Categoria;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.Producto;
import mx.edu.utez.service_punto_de_venta.catalogo.entity.TipoVenta;
import mx.edu.utez.service_punto_de_venta.catalogo.repository.CategoriaRepository;
import mx.edu.utez.service_punto_de_venta.catalogo.repository.ProductoRepository;
import mx.edu.utez.service_punto_de_venta.ventas.dto.VentaDTO;
import mx.edu.utez.service_punto_de_venta.ventas.entity.MetodoPago;
import mx.edu.utez.service_punto_de_venta.ventas.service.VentaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner inicializar(RolRepository roles, UsuarioRepository usuarios, PasswordEncoder encoder,
                                  @Value("${PV_ADMIN_USER:}") String username,
                                  @Value("${PV_ADMIN_PASSWORD:}") String password,
                                  @Value("${PV_DEMO_DATA_ENABLED:false}") boolean demoEnabled,
                                  @Value("${PV_DEMO_EMPLOYEE_PASSWORD:Empleado123!}") String demoPassword,
                                  CategoriaRepository categorias, ProductoRepository productos,
                                  VentaService ventas) {
        return args -> {
            for (String nombre : new String[]{"ADMINISTRADOR", "EMPLEADO"}) {
                if (roles.findByNombre(nombre).isEmpty()) roles.save(new Rol(null, nombre));
            }
            if (username != null && !username.isBlank() && password != null && password.length() >= 8
                    && !usuarios.existsByUsername(username)) {
                Usuario admin = new Usuario();
                admin.setNombre("Administrador");
                admin.setUsername(username);
                admin.setPassword(encoder.encode(password));
                admin.setRol(roles.findByNombre("ADMINISTRADOR").orElseThrow());
                admin.setActivo(true);
                usuarios.save(admin);
            }

            if (demoEnabled) {
                inicializarDatosDemo(roles, usuarios, encoder, demoPassword, categorias, productos, ventas);
            }
        };
    }

    private void inicializarDatosDemo(RolRepository roles, UsuarioRepository usuarios, PasswordEncoder encoder,
                                      String demoPassword, CategoriaRepository categorias,
                                      ProductoRepository productos, VentaService ventas) {
        if (demoPassword == null || demoPassword.length() < 8) {
            throw new IllegalStateException("PV_DEMO_EMPLOYEE_PASSWORD debe tener al menos 8 caracteres");
        }

        boolean primerSeed = !usuarios.existsByUsername("demo_cajero_01")
                && !usuarios.existsByUsername("demo_cajero_02");
        var rolEmpleado = roles.findByNombre("EMPLEADO").orElseThrow();
        Usuario cajero1 = obtenerOCrearEmpleado(usuarios, encoder, rolEmpleado,
                "demo_cajero_01", "Cajero de ejemplo 1", demoPassword);
        Usuario cajero2 = obtenerOCrearEmpleado(usuarios, encoder, rolEmpleado,
                "demo_cajero_02", "Cajero de ejemplo 2", demoPassword);

        Categoria categoria = categorias.findByNombreIgnoreCase("Abarrotes de ejemplo")
                .orElseGet(() -> categorias.save(new Categoria(null, "Abarrotes de ejemplo",
                        "Categoría creada para datos de demostración", true)));

        List<Producto> productosDemo = List.of(
                producto(productos, categoria, "Arroz 1 kg", "9900000000001", "28.00"),
                producto(productos, categoria, "Frijol negro 1 kg", "9900000000002", "36.00"),
                producto(productos, categoria, "Aceite vegetal 1 L", "9900000000003", "44.00"),
                producto(productos, categoria, "Leche entera 1 L", "9900000000004", "29.00"),
                producto(productos, categoria, "Huevo blanco 12 pzas", "9900000000005", "65.00")
        );

        // La existencia de las cuentas demo marca que el seed inicial ya se ejecutó.
        // Así las tres ventas de ejemplo no se vuelven a insertar en cada reinicio.
        if (primerSeed) {
            registrarVentaDemo(ventas, cajero1, productosDemo.get(0), 2,
                    productosDemo.get(1), 1);
            registrarVentaDemo(ventas, cajero2, productosDemo.get(2), 1,
                    productosDemo.get(3), 2);
            registrarVentaDemo(ventas, cajero1, productosDemo.get(4), 1,
                    productosDemo.get(0), 1);
        }
    }

    private Usuario obtenerOCrearEmpleado(UsuarioRepository usuarios, PasswordEncoder encoder,
                                          Rol rol, String username, String nombre, String password) {
        return usuarios.findByUsername(username).orElseGet(() -> {
            Usuario empleado = new Usuario();
            empleado.setNombre(nombre);
            empleado.setUsername(username);
            empleado.setPassword(encoder.encode(password));
            empleado.setRol(rol);
            empleado.setActivo(true);
            return usuarios.save(empleado);
        });
    }

    private Producto producto(ProductoRepository productos, Categoria categoria, String nombre,
                              String codigo, String precio) {
        return productos.findByCodigoBarras(codigo).orElseGet(() -> {
            Producto producto = new Producto();
            producto.setNombre(nombre);
            producto.setCodigoBarras(codigo);
            producto.setCategoria(categoria);
            producto.setDescripcion("Producto de demostración");
            producto.setTipoVenta(TipoVenta.PIEZA);
            producto.setUnidadMedida("pieza");
            producto.setCostoReferencia(new BigDecimal(precio).multiply(new BigDecimal("0.75")));
            producto.setPrecioVenta(new BigDecimal(precio));
            producto.setExistencia(new BigDecimal("100.000"));
            producto.setStockMinimo(new BigDecimal("10.000"));
            producto.setActivo(true);
            return productos.save(producto);
        });
    }

    private void registrarVentaDemo(VentaService ventas, Usuario empleado,
                                    Producto primero, int cantidadPrimero,
                                    Producto segundo, int cantidadSegundo) {
        BigDecimal total = primero.getPrecioVenta().multiply(BigDecimal.valueOf(cantidadPrimero))
                .add(segundo.getPrecioVenta().multiply(BigDecimal.valueOf(cantidadSegundo)));
        VentaDTO venta = new VentaDTO();
        VentaDTO.Linea linea1 = new VentaDTO.Linea();
        linea1.setProductoId(primero.getId());
        linea1.setCantidad(BigDecimal.valueOf(cantidadPrimero));
        VentaDTO.Linea linea2 = new VentaDTO.Linea();
        linea2.setProductoId(segundo.getId());
        linea2.setCantidad(BigDecimal.valueOf(cantidadSegundo));
        venta.setProductos(List.of(linea1, linea2));
        VentaDTO.Abono pago = new VentaDTO.Abono();
        pago.setMetodo(MetodoPago.EFECTIVO);
        pago.setMonto(total);
        venta.setPagos(List.of(pago));
        ventas.create(venta, empleado.getId());
    }
}
