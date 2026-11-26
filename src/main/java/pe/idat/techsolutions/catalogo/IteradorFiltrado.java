package pe.idat.techsolutions.catalogo;

import pe.idat.techsolutions.modelo.Producto;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

// Patrón Iterator: recorre solo los productos que cumplen el filtro
public class IteradorFiltrado implements Iterator<Producto> {
    private final List<Producto> productos;
    private final FiltroCatalogo filtro;
    private int posicion = 0;

    IteradorFiltrado(List<Producto> productos, FiltroCatalogo filtro) {
        this.productos = productos;
        this.filtro = filtro;
    }

    @Override
    public boolean hasNext() {
        while (posicion < productos.size()) {
            if (filtro.cumple(productos.get(posicion))) {
                return true;
            }
            posicion++;
        }
        return false;
    }

    @Override
    public Producto next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        return productos.get(posicion++);
    }
}
