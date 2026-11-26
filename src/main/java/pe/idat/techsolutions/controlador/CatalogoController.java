package pe.idat.techsolutions.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.idat.techsolutions.catalogo.Catalogo;
import pe.idat.techsolutions.catalogo.FiltroCatalogo;
import pe.idat.techsolutions.servicio.ConfiguracionService;
import pe.idat.techsolutions.servicio.ProductoService;

@Controller
public class CatalogoController {
    private static final int POR_PAGINA = 6;
    private final ProductoService productos;
    private final ConfiguracionService configuracion;

    public CatalogoController(ProductoService productos, ConfiguracionService configuracion) {
        this.productos = productos;
        this.configuracion = configuracion;
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(defaultValue = "") String texto,
                           @RequestParam(defaultValue = "") String categoria,
                           @RequestParam(defaultValue = "1") int pagina, Model modelo) {
        Catalogo catalogo = productos.catalogo();
        FiltroCatalogo filtro = new FiltroCatalogo(texto, categoria);
        modelo.addAttribute("pagina", catalogo.pagina(pagina, POR_PAGINA, filtro));
        modelo.addAttribute("categorias", catalogo.categorias());
        modelo.addAttribute("texto", texto);
        modelo.addAttribute("categoria", categoria);
        modelo.addAttribute("estrategia", configuracion.estrategiaActual());
        return "catalogo";
    }
}
