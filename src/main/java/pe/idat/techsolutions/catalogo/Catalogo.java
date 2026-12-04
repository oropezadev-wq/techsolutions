package pe.idat.techsolutions.catalogo;

import pe.idat.techsolutions.modelo.Producto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

// Patrón Iterator: el catálogo entrega iteradores y quien lo usa no sabe cómo guarda los productos
public class Catalogo implements Iterable<Producto> {
    private final List<Producto> productos;

    public Catalogo(List<Producto> productos) {
        this.productos = new ArrayList<>(productos);
        this.productos.sort(Comparator.comparing(Producto::getCategoria).thenComparing(Producto::getNombre));
    }

    @Override
    public Iterator<Producto> iterator() {
        return iterador(FiltroCatalogo.ninguno());
    }

    // GRASP Creador: el catálogo guarda los productos, por eso él crea su iterador
    public Iterator<Producto> iterador(FiltroCatalogo filtro) {
        return new IteradorFiltrado(productos, filtro);
    }

    public PaginaCatalogo pagina(int numero, int tamano, FiltroCatalogo filtro) {
        if (tamano <= 0) {
            throw new IllegalArgumentException("El tamaño de página debe ser mayor que cero");
        }
        int inicio = (Math.max(numero, 1) - 1) * tamano;
        List<Producto> enPagina = new ArrayList<>();
        int total = 0;
        Iterator<Producto> it = iterador(filtro);
        while (it.hasNext()) {
            Producto producto = it.next();
            if (total >= inicio && enPagina.size() < tamano) {
                enPagina.add(producto);
            }
            total++;
        }
        int totalPaginas = Math.max(1, (total + tamano - 1) / tamano);
        int paginaActual = Math.min(Math.max(numero, 1), totalPaginas);
        if (paginaActual != Math.max(numero, 1)) {
            return pagina(paginaActual, tamano, filtro);
        }
        return new PaginaCatalogo(enPagina, paginaActual, totalPaginas, total);
    }

    public List<String> categorias() {
        List<String> lista = new ArrayList<>();
        for (Producto producto : this) {
            if (!lista.contains(producto.getCategoria())) {
                lista.add(producto.getCategoria());
            }
        }
        return lista;
    }
}
