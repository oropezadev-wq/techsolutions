package pe.idat.techsolutions.inventario;

import pe.idat.techsolutions.modelo.Producto;

// Patrón Observer: quien quiera enterarse del stock bajo implementa esta interfaz
public interface ObservadorStock {
    void stockBajo(Producto producto);
}
