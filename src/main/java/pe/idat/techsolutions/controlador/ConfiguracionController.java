package pe.idat.techsolutions.controlador;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.idat.techsolutions.modelo.Rol;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.precio.TipoEstrategia;
import pe.idat.techsolutions.servicio.ConfiguracionService;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class ConfiguracionController {
    private final ConfiguracionService configuracion;

    public ConfiguracionController(ConfiguracionService configuracion) {
        this.configuracion = configuracion;
    }

    @GetMapping("/configuracion")
    public String ver(HttpSession sesion, Model modelo) {
        modelo.addAttribute("esAdministrador", esAdministrador(sesion));
        modelo.addAttribute("pasarelas", configuracion.todasLasPasarelas());
        modelo.addAttribute("configuracion", configuracion);
        modelo.addAttribute("tipos", TipoEstrategia.values());
        modelo.addAttribute("estrategia", configuracion.estrategiaActual());
        return "configuracion";
    }

    @PostMapping("/configuracion/pasarelas")
    public String pasarelas(@RequestParam(name = "habilitadas", required = false) List<String> habilitadas,
                            HttpSession sesion, RedirectAttributes redireccion) {
        if (!esAdministrador(sesion)) {
            redireccion.addFlashAttribute("error", "Solo el administrador puede cambiar las pasarelas");
            return "redirect:/configuracion";
        }
        configuracion.guardarPasarelas(habilitadas);
        redireccion.addFlashAttribute("mensaje", "Pasarelas actualizadas");
        return "redirect:/configuracion";
    }

    @PostMapping("/configuracion/precios")
    public String precios(@RequestParam(required = false) TipoEstrategia tipo,
                          @RequestParam(required = false) BigDecimal porcentaje,
                          @RequestParam(defaultValue = "false") boolean temporadaAlta,
                          HttpSession sesion, RedirectAttributes redireccion) {
        if (!esAdministrador(sesion)) {
            redireccion.addFlashAttribute("error", "Solo el administrador puede cambiar la estrategia de precios");
            return "redirect:/configuracion";
        }
        try {
            configuracion.cambiarEstrategia(tipo, porcentaje, temporadaAlta);
            redireccion.addFlashAttribute("mensaje", "Estrategia de precios: " + configuracion.estrategiaActual().getDescripcion());
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/configuracion";
    }

    private boolean esAdministrador(HttpSession sesion) {
        Usuario usuario = (Usuario) sesion.getAttribute(SesionInterceptor.USUARIO);
        return usuario != null && usuario.tieneRol(Rol.ADMINISTRADOR);
    }
}
