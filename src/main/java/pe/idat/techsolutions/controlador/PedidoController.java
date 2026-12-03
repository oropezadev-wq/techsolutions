package pe.idat.techsolutions.controlador;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.pago.ResultadoPago;
import pe.idat.techsolutions.pedido.ComandoBase;
import pe.idat.techsolutions.servicio.PasarelaService;
import pe.idat.techsolutions.servicio.PrecioService;
import pe.idat.techsolutions.servicio.PagoService;
import pe.idat.techsolutions.servicio.PedidoService;
import pe.idat.techsolutions.servicio.ProductoService;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// GRASP Controlador: recibe los eventos de las pantallas de pedidos y los delega en los servicios
@Controller
public class PedidoController {
    private final PedidoService pedidos;
    private final ProductoService productos;
    private final PagoService pagos;
    private final PasarelaService pasarelas;
    private final PrecioService precios;

    public PedidoController(PedidoService pedidos, ProductoService productos, PagoService pagos,
                            PasarelaService pasarelas, PrecioService precios) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.pagos = pagos;
        this.pasarelas = pasarelas;
        this.precios = precios;
    }

    @GetMapping("/pedidos")
    public String lista(Model modelo) {
        modelo.addAttribute("pedidos", pedidos.listar());
        return "pedidos/lista";
    }

    @GetMapping("/pedidos/nuevo")
    public String nuevo(Model modelo) {
        modelo.addAttribute("productos", productos.catalogo());
        modelo.addAttribute("estrategia", precios.estrategiaActual());
        return "pedidos/nuevo";
    }

    @PostMapping("/pedidos")
    public String crear(@RequestParam(defaultValue = "") String cliente,
                        @RequestParam(name = "codigo", required = false) List<String> codigos,
                        @RequestParam(name = "cantidad", required = false) List<Integer> cantidades,
                        HttpSession sesion, RedirectAttributes redireccion) {
        Map<String, Integer> items = new LinkedHashMap<>();
        if (codigos != null && cantidades != null) {
            for (int i = 0; i < codigos.size() && i < cantidades.size(); i++) {
                if (cantidades.get(i) != null && cantidades.get(i) > 0) {
                    items.put(codigos.get(i), cantidades.get(i));
                }
            }
        }
        try {
            Pedido pedido = pedidos.crear(cliente, items, usuario(sesion).getUsuario());
            redireccion.addFlashAttribute("mensaje", "Pedido " + pedido.getCodigo() + " creado");
            return "redirect:/pedidos/" + pedido.getNumero();
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos/nuevo";
        }
    }

    @GetMapping("/pedidos/{numero}")
    public String detalle(@PathVariable int numero, Model modelo, RedirectAttributes redireccion) {
        try {
            modelo.addAttribute("pedido", pedidos.buscar(numero));
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos";
        }
        modelo.addAttribute("historial", pedidos.historialDe(numero));
        modelo.addAttribute("pasarelas", pasarelas.habilitadas());
        return "pedidos/detalle";
    }

    @PostMapping("/pedidos/{numero}/procesar")
    public String procesar(@PathVariable int numero, HttpSession sesion, RedirectAttributes redireccion) {
        return ejecutar(numero, redireccion, "Pedido procesado: se descontó el stock",
                () -> pedidos.procesar(numero, usuario(sesion).getUsuario()));
    }

    @PostMapping("/pedidos/{numero}/descuento")
    public String descuento(@PathVariable int numero, @RequestParam(required = false) BigDecimal porcentaje,
                            HttpSession sesion, RedirectAttributes redireccion) {
        return ejecutar(numero, redireccion, "Descuento aplicado",
                () -> pedidos.aplicarDescuento(numero, porcentaje, usuario(sesion).getUsuario()));
    }

    @PostMapping("/pedidos/{numero}/cancelar")
    public String cancelar(@PathVariable int numero, HttpSession sesion, RedirectAttributes redireccion) {
        return ejecutar(numero, redireccion, "Pedido cancelado",
                () -> pedidos.cancelar(numero, usuario(sesion).getUsuario()));
    }

    @PostMapping("/pedidos/{numero}/deshacer")
    public String deshacer(@PathVariable int numero, RedirectAttributes redireccion) {
        try {
            ComandoBase deshecho = pedidos.deshacer(numero);
            redireccion.addFlashAttribute("mensaje", "Se deshizo: " + deshecho.getDescripcion());
            if (deshecho.getDescripcion().startsWith("Crear")) {
                return "redirect:/pedidos";
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + numero;
    }

    @PostMapping("/pedidos/{numero}/pagar")
    public String pagar(@PathVariable int numero, @RequestParam(defaultValue = "") String pasarela,
                        @RequestParam(defaultValue = "") String cuenta, RedirectAttributes redireccion) {
        try {
            ResultadoPago resultado = pagos.cobrar(numero, pasarela, cuenta);
            if (resultado.isAprobado()) {
                redireccion.addFlashAttribute("mensaje", "Pago aprobado con " + pasarela + ", operación "
                        + resultado.getCodigoOperacion());
            } else {
                redireccion.addFlashAttribute("error", resultado.getMensaje());
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + numero;
    }

    private String ejecutar(int numero, RedirectAttributes redireccion, String exito, Runnable accion) {
        try {
            accion.run();
            redireccion.addFlashAttribute("mensaje", exito);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + numero;
    }

    private Usuario usuario(HttpSession sesion) {
        return (Usuario) sesion.getAttribute(SesionInterceptor.USUARIO);
    }
}
