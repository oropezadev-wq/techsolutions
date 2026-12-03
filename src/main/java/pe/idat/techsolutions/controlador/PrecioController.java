package pe.idat.techsolutions.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.idat.techsolutions.precio.TipoEstrategia;
import pe.idat.techsolutions.servicio.PrecioService;

import java.math.BigDecimal;

// GRASP Controlador: recibe la pantalla de estrategia de precios y delega en PrecioService.
// Solo el administrador llega aquí: lo controla SesionInterceptor con el rol.
@Controller
public class PrecioController {
    private final PrecioService precios;

    public PrecioController(PrecioService precios) {
        this.precios = precios;
    }

    @GetMapping("/configuracion/precios")
    public String ver(Model modelo) {
        modelo.addAttribute("tipos", TipoEstrategia.values());
        modelo.addAttribute("estrategia", precios.estrategiaActual());
        return "precios";
    }

    @PostMapping("/configuracion/precios")
    public String guardar(@RequestParam(required = false) TipoEstrategia tipo,
                          @RequestParam(required = false) BigDecimal porcentaje,
                          @RequestParam(defaultValue = "false") boolean temporadaAlta,
                          RedirectAttributes redireccion) {
        try {
            precios.cambiarEstrategia(tipo, porcentaje, temporadaAlta);
            redireccion.addFlashAttribute("mensaje", "Estrategia de precios: " + precios.estrategiaActual().getDescripcion());
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/configuracion/precios";
    }
}
