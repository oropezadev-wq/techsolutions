package pe.idat.techsolutions.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.idat.techsolutions.servicio.PasarelaService;

import java.util.List;

// GRASP Controlador: recibe la pantalla de pasarelas y delega en PasarelaService.
// Solo el administrador llega aquí: lo controla SesionInterceptor con el rol.
@Controller
public class PasarelaController {
    private final PasarelaService pasarelas;

    public PasarelaController(PasarelaService pasarelas) {
        this.pasarelas = pasarelas;
    }

    @GetMapping("/configuracion/pasarelas")
    public String ver(Model modelo) {
        modelo.addAttribute("pasarelas", pasarelas.todas());
        modelo.addAttribute("servicio", pasarelas);
        return "pasarelas";
    }

    @PostMapping("/configuracion/pasarelas")
    public String guardar(@RequestParam(name = "habilitadas", required = false) List<String> habilitadas,
                          RedirectAttributes redireccion) {
        pasarelas.guardarHabilitadas(habilitadas);
        redireccion.addFlashAttribute("mensaje", "Pasarelas actualizadas");
        return "redirect:/configuracion/pasarelas";
    }
}
