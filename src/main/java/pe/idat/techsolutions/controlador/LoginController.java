package pe.idat.techsolutions.controlador;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.idat.techsolutions.servicio.AutenticacionService;

@Controller
public class LoginController {
    private final AutenticacionService autenticacion;

    public LoginController(AutenticacionService autenticacion) {
        this.autenticacion = autenticacion;
    }

    @GetMapping("/login")
    public String formulario() {
        return "login";
    }

    @PostMapping("/login")
    public String ingresar(@RequestParam String usuario, @RequestParam String clave, HttpSession sesion, Model modelo) {
        try {
            sesion.setAttribute(SesionInterceptor.USUARIO, autenticacion.iniciarSesion(usuario, clave));
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            modelo.addAttribute("usuario", usuario);
            return "login";
        }
    }

    @PostMapping("/salir")
    public String salir(HttpSession sesion) {
        sesion.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/catalogo";
    }
}
