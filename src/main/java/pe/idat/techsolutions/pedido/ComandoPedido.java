package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.Pedido;

// Patrón Command: cada acción sobre un pedido es un objeto que se puede guardar y deshacer
public interface ComandoPedido {
    void ejecutar();

    void deshacer();

    String getDescripcion();

    Pedido getPedido();
}
