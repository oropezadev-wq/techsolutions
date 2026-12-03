package pe.idat.techsolutions.servicio;

import org.springframework.stereotype.Service;
import pe.idat.techsolutions.modelo.LineaPedido;
import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.modelo.Producto;
import pe.idat.techsolutions.pedido.AplicarDescuentoComando;
import pe.idat.techsolutions.pedido.CancelarPedidoComando;
import pe.idat.techsolutions.pedido.ComandoBase;
import pe.idat.techsolutions.pedido.CrearPedidoComando;
import pe.idat.techsolutions.pedido.HistorialComandos;
import pe.idat.techsolutions.pedido.ProcesarPedidoComando;
import pe.idat.techsolutions.precio.CalculadoraPrecio;
import pe.idat.techsolutions.repositorio.PedidoRepositorio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// GRASP Controlador: coordina el caso de uso "gestionar pedidos" sin que la pantalla conozca los comandos
@Service
public class PedidoService {
    private final PedidoRepositorio pedidos;
    private final ProductoService productos;
    private final CalculadoraPrecio calculadora;
    private final HistorialComandos historial;

    public PedidoService(PedidoRepositorio pedidos, ProductoService productos, CalculadoraPrecio calculadora,
                         HistorialComandos historial) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.calculadora = calculadora;
        this.historial = historial;
    }

    public Pedido crear(String cliente, Map<String, Integer> cantidades, String usuario) {
        return crear(cliente, cantidades, usuario, LocalDateTime.now());
    }

    public Pedido crear(String cliente, Map<String, Integer> cantidades, String usuario, LocalDateTime fecha) {
        // GRASP Creador: el servicio tiene los datos para crear cada línea (producto, cantidad y precio)
        List<LineaPedido> lineas = new ArrayList<>();
        for (Map.Entry<String, Integer> item : cantidades.entrySet()) {
            if (item.getValue() == null || item.getValue() <= 0) {
                continue;
            }
            Producto producto = productos.buscar(item.getKey());
            BigDecimal precio = calculadora.precioDe(producto, item.getValue());
            lineas.add(new LineaPedido(producto, item.getValue(), precio));
        }
        Pedido pedido = new Pedido(pedidos.siguienteNumero(), cliente, usuario, fecha, lineas);
        historial.ejecutar(new CrearPedidoComando(pedido, usuario, pedidos));
        return pedido;
    }

    public void procesar(int numero, String usuario) {
        historial.ejecutar(new ProcesarPedidoComando(buscar(numero), usuario));
    }

    public void aplicarDescuento(int numero, BigDecimal porcentaje, String usuario) {
        historial.ejecutar(new AplicarDescuentoComando(buscar(numero), usuario, porcentaje));
    }

    public void cancelar(int numero, String usuario) {
        historial.ejecutar(new CancelarPedidoComando(buscar(numero), usuario));
    }

    public ComandoBase deshacer(int numero) {
        buscar(numero);
        return historial.deshacerUltimo(numero);
    }

    public List<ComandoBase> historialDe(int numero) {
        return historial.dePedido(numero);
    }

    public Pedido buscar(int numero) {
        return pedidos.buscar(numero)
                .orElseThrow(() -> new IllegalArgumentException("No existe el pedido " + numero));
    }

    public List<Pedido> listar() {
        return pedidos.listar();
    }
}
