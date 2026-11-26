package pe.idat.techsolutions.catalogo;

import pe.idat.techsolutions.modelo.Producto;

import java.util.List;

public class PaginaCatalogo {
    private final List<Producto> productos;
    private final int numero;
    private final int totalPaginas;
    private final int totalProductos;

    public PaginaCatalogo(List<Producto> productos, int numero, int totalPaginas, int totalProductos) {
        this.productos = List.copyOf(productos);
        this.numero = numero;
        this.totalPaginas = totalPaginas;
        this.totalProductos = totalProductos;
    }

    public boolean hayAnterior() {
        return numero > 1;
    }

    public boolean haySiguiente() {
        return numero < totalPaginas;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public int getNumero() {
        return numero;
    }

    public int getTotalPaginas() {
        return totalPaginas;
    }

    public int getTotalProductos() {
        return totalProductos;
    }
}
