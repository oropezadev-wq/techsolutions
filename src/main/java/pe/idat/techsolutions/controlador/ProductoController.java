package pe.idat.techsolutions.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.idat.techsolutions.servicio.ProductoService;

@Controller
public class ProductoController {
    private final ProductoService productos;

    public ProductoController(ProductoService productos) {
        this.productos = productos;
    }

    @GetMapping("/productos")
    public String lista(Model modelo) {
        modelo.addAttribute("productos", productos.catalogo());
        return "productos";
    }

    @PostMapping("/productos/{codigo}/minimo")
    public String cambiarMinimo(@PathVariable String codigo, @RequestParam(required = false) Integer stockMinimo,
                                RedirectAttributes redireccion) {
        try {
            productos.cambiarStockMinimo(codigo, stockMinimo == null ? -1 : stockMinimo);
            redireccion.addFlashAttribute("mensaje", "Stock mínimo de " + codigo + " actualizado");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    @PostMapping("/productos/{codigo}/reponer")
    public String reponer(@PathVariable String codigo, @RequestParam(required = false) Integer cantidad,
                          RedirectAttributes redireccion) {
        try {
            productos.reponer(codigo, cantidad == null ? 0 : cantidad);
            redireccion.addFlashAttribute("mensaje", "Stock de " + codigo + " repuesto");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }
}
