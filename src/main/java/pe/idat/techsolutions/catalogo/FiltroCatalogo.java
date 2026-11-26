package pe.idat.techsolutions.catalogo;

import pe.idat.techsolutions.modelo.Producto;

public class FiltroCatalogo {
    private final String texto;
    private final String categoria;

    public FiltroCatalogo(String texto, String categoria) {
        this.texto = texto == null ? "" : texto.trim().toLowerCase();
        this.categoria = categoria == null ? "" : categoria.trim();
    }

    public static FiltroCatalogo ninguno() {
        return new FiltroCatalogo("", "");
    }

    public boolean cumple(Producto producto) {
        boolean coincideTexto = texto.isEmpty()
                || producto.getNombre().toLowerCase().contains(texto)
                || producto.getCodigo().toLowerCase().contains(texto);
        boolean coincideCategoria = categoria.isEmpty() || categoria.equals(producto.getCategoria());
        return coincideTexto && coincideCategoria;
    }

    public String getTexto() {
        return texto;
    }

    public String getCategoria() {
        return categoria;
    }
}
