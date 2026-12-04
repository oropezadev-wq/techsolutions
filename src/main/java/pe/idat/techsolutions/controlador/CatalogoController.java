package pe.idat.techsolutions.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.idat.techsolutions.catalogo.Catalogo;
import pe.idat.techsolutions.catalogo.FiltroCatalogo;
import pe.idat.techsolutions.servicio.PrecioService;
import pe.idat.techsolutions.servicio.ProductoService;

// GRASP Controlador: recibe la búsqueda de la pantalla y pide la página al catálogo
@Controller
public class CatalogoController {
    private static final int POR_PAGINA = 6;
    private final ProductoService productos;
    private final PrecioService precios;

    public CatalogoController(ProductoService productos, PrecioService precios) {
        this.productos = productos;
        this.precios = precios;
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
        modelo.addAttribute("estrategia", precios.estrategiaActual());
        return "catalogo";
    }
}
