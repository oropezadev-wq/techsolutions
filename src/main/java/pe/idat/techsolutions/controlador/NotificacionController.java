package pe.idat.techsolutions.controlador;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.idat.techsolutions.inventario.BandejaNotificaciones;
import pe.idat.techsolutions.modelo.Usuario;

@Controller
public class NotificacionController {
    private final BandejaNotificaciones bandeja;

    public NotificacionController(BandejaNotificaciones bandeja) {
        this.bandeja = bandeja;
    }

    @GetMapping("/notificaciones")
    public String lista(HttpSession sesion, Model modelo) {
        Usuario usuario = (Usuario) sesion.getAttribute(SesionInterceptor.USUARIO);
        modelo.addAttribute("notificaciones", bandeja.deRol(usuario.getRol()));
        return "notificaciones";
    }
}
