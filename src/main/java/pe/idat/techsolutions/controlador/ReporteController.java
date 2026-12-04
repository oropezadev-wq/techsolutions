package pe.idat.techsolutions.controlador;

import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.reporte.AccesoDenegadoException;
import pe.idat.techsolutions.reporte.ServicioReportes;

import java.time.YearMonth;

// GRASP Controlador: recibe el pedido del reporte y lo delega en el proxy
@Controller
public class ReporteController {
    private final ServicioReportes reportes;

    // Recibe la interfaz: en ejecución es el proxy, no el servicio real
    public ReporteController(ServicioReportes reportes) {
        this.reportes = reportes;
    }

    @GetMapping("/reportes")
    public String reporte(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth periodo,
                          HttpSession sesion, Model modelo) {
        YearMonth mes = periodo == null ? YearMonth.now() : periodo;
        modelo.addAttribute("periodo", mes);
        try {
            Usuario usuario = (Usuario) sesion.getAttribute(SesionInterceptor.USUARIO);
            modelo.addAttribute("reporte", reportes.generar(usuario, mes));
        } catch (AccesoDenegadoException e) {
            modelo.addAttribute("error", e.getMessage());
        }
        return "reportes";
    }
}
