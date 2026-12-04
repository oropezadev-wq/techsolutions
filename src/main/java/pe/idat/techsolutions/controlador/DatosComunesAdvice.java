package pe.idat.techsolutions.controlador;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pe.idat.techsolutions.inventario.BandejaNotificaciones;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.precio.DescuentosPermitidos;

import java.util.List;

// Pone el usuario de la sesión y sus avisos en todas las pantallas
@ControllerAdvice
public class DatosComunesAdvice {
    private final BandejaNotificaciones bandeja;

    public DatosComunesAdvice(BandejaNotificaciones bandeja) {
        this.bandeja = bandeja;
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(HttpSession sesion) {
        return (Usuario) sesion.getAttribute(SesionInterceptor.USUARIO);
    }

    // La misma lista que valida el servidor, para que la pantalla no ofrezca otros valores
    @ModelAttribute("descuentosPermitidos")
    public List<Integer> descuentosPermitidos() {
        return DescuentosPermitidos.VALORES;
    }

    @ModelAttribute("avisosPendientes")
    public int avisosPendientes(HttpSession sesion) {
        Usuario usuario = (Usuario) sesion.getAttribute(SesionInterceptor.USUARIO);
        return usuario == null ? 0 : bandeja.deRol(usuario.getRol()).size();
    }
}
