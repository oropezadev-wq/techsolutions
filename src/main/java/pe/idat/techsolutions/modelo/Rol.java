package pe.idat.techsolutions.modelo;

public enum Rol {
    ADMINISTRADOR("Administrador"),
    GERENTE("Gerente"),
    CONTADOR("Contador"),
    COMPRAS("Compras"),
    VENDEDOR("Vendedor");

    private final String nombre;

    Rol(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
