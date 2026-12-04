package pe.idat.techsolutions.modelo;

import java.util.Set;

// Cada perfil trae las opciones que puede abrir; así el menú y los permisos no usan un if por rol
public enum Rol {
    ADMINISTRADOR("Administrador", "catalogo", "reportes", "pasarelas", "precios"),
    GERENTE("Gerente", "catalogo", "pedidos", "productos", "reportes"),
    CONTADOR("Contador", "catalogo", "pedidos", "reportes"),
    COMPRAS("Compras", "catalogo", "productos", "inventario", "reportes"),
    VENDEDOR("Vendedor", "catalogo", "ventas", "pedidos", "reportes");

    private final String nombre;
    private final Set<String> secciones;

    Rol(String nombre, String... secciones) {
        this.nombre = nombre;
        this.secciones = Set.of(secciones);
    }

    public boolean puedeEntrar(String seccion) {
        return secciones.contains(seccion);
    }

    public String getNombre() {
        return nombre;
    }
}
