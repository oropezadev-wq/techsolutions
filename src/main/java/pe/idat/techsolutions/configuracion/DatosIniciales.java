package pe.idat.techsolutions.configuracion;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.modelo.Producto;
import pe.idat.techsolutions.modelo.Rol;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.repositorio.UsuarioRepositorio;
import pe.idat.techsolutions.servicio.PagoService;
import pe.idat.techsolutions.servicio.PedidoService;
import pe.idat.techsolutions.servicio.ProductoService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// Datos de ejemplo para probar el sistema; se guardan en memoria
@Component
public class DatosIniciales implements CommandLineRunner {
    private final UsuarioRepositorio usuarios;
    private final ProductoService productos;
    private final PedidoService pedidos;
    private final PagoService pagos;

    public DatosIniciales(UsuarioRepositorio usuarios, ProductoService productos, PedidoService pedidos,
                          PagoService pagos) {
        this.usuarios = usuarios;
        this.productos = productos;
        this.pedidos = pedidos;
        this.pagos = pagos;
    }

    @Override
    public void run(String... args) {
        usuarios.guardar(new Usuario("admin", "123", "Ana Administradora", Rol.ADMINISTRADOR));
        usuarios.guardar(new Usuario("gerente", "123", "Gustavo Gerente", Rol.GERENTE));
        usuarios.guardar(new Usuario("contador", "123", "Carla Contadora", Rol.CONTADOR));
        usuarios.guardar(new Usuario("compras", "123", "Pedro Compras", Rol.COMPRAS));
        usuarios.guardar(new Usuario("vendedor", "123", "Valeria Vendedora", Rol.VENDEDOR));

        producto("CMP-001", "Laptop 14\" Core i5 16 GB", "Cómputo", "2899.00", 12, 4);
        producto("CMP-002", "Laptop 15\" Ryzen 7 16 GB", "Cómputo", "3299.00", 8, 3);
        producto("CMP-003", "PC de escritorio Core i3", "Cómputo", "1899.00", 6, 2);
        producto("CMP-004", "Monitor 24\" Full HD", "Cómputo", "549.00", 20, 5);
        producto("ACC-001", "Mouse inalámbrico", "Accesorios", "59.90", 60, 15);
        producto("ACC-002", "Teclado USB en español", "Accesorios", "69.90", 45, 10);
        producto("ACC-003", "Audífonos con micrófono", "Accesorios", "89.00", 30, 8);
        producto("ACC-004", "Disco SSD 1 TB", "Accesorios", "329.00", 18, 5);
        producto("ACC-005", "Memoria USB 64 GB", "Accesorios", "35.00", 80, 20);
        producto("IMP-001", "Impresora multifuncional tinta", "Impresión", "699.00", 9, 3);
        producto("IMP-002", "Impresora térmica de boletas", "Impresión", "459.00", 7, 3);
        producto("IMP-003", "Botella de tinta negra", "Impresión", "39.90", 50, 12);
        producto("RED-001", "Router Wi-Fi 6", "Redes", "289.00", 14, 4);
        producto("RED-002", "Switch de 8 puertos", "Redes", "149.00", 10, 3);
        producto("RED-003", "Cable de red Cat 6 (30 m)", "Redes", "79.00", 25, 6);
        producto("RED-004", "Access point para techo", "Redes", "389.00", 8, 2);
        producto("RED-005", "Adaptador Wi-Fi USB", "Redes", "49.90", 35, 8);
        producto("RED-006", "Repetidor de señal Wi-Fi", "Redes", "119.00", 16, 4);
        producto("RED-007", "Patch panel de 24 puertos", "Redes", "259.00", 5, 2);
        producto("SOF-001", "Licencia antivirus 1 año", "Software", "119.00", 40, 10);

        LocalDateTime mesPasado = LocalDateTime.now().minusMonths(1).withDayOfMonth(10).withHour(10);
        pedidoPagado("Bodega San Martín", "vendedor", mesPasado, "Yape", "987654321", "CMP-001", 2, "ACC-001", 2);
        pedidoPagado("Farmacia Salud Total", "vendedor", mesPasado.plusDays(3), "PayPal", "compras@saludtotal.pe", "IMP-002", 1, "IMP-003", 4);
        pedidoPagado("Librería El Saber", "vendedor", mesPasado.plusDays(8), "Plin", "912345678", "CMP-004", 2, "ACC-002", 2);
        Pedido cancelado = pedidos.crear("Minimarket Los Andes", lineas("RED-001", 1), "vendedor", mesPasado.plusDays(12));
        pedidos.cancelar(cancelado.getNumero(), "vendedor");

        LocalDateTime esteMes = LocalDateTime.now().withDayOfMonth(1).withHour(9);
        pedidoPagado("Restaurante Sabor Criollo", "vendedor", esteMes, "Yape", "945678123", "IMP-002", 4, "ACC-005", 3);
        Pedido conDescuento = pedidos.crear("Ferretería El Constructor", lineas("CMP-002", 1, "RED-002", 1), "vendedor", esteMes.plusHours(5));
        pedidos.aplicarDescuento(conDescuento.getNumero(), new BigDecimal("5"), "vendedor");
        pedidos.procesar(conDescuento.getNumero(), "vendedor");
        pedidos.crear("Clínica Dental Sonrisas", lineas("CMP-003", 1, "ACC-003", 2), "vendedor", LocalDateTime.now().minusHours(2));
    }

    private void producto(String codigo, String nombre, String categoria, String precio, int stock, int minimo) {
        productos.registrar(new Producto(codigo, nombre, categoria, new BigDecimal(precio), stock, minimo));
    }

    private Map<String, Integer> lineas(Object... codigoYCantidad) {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        for (int i = 0; i < codigoYCantidad.length; i += 2) {
            mapa.put((String) codigoYCantidad[i], (Integer) codigoYCantidad[i + 1]);
        }
        return mapa;
    }

    private void pedidoPagado(String cliente, String vendedor, LocalDateTime fecha, String pasarela, String cuenta,
                              Object... codigoYCantidad) {
        Pedido pedido = pedidos.crear(cliente, lineas(codigoYCantidad), vendedor, fecha);
        pedidos.procesar(pedido.getNumero(), vendedor);
        pagos.cobrar(pedido.getNumero(), pasarela, cuenta);
    }
}
