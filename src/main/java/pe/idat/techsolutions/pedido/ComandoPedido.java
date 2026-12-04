package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.Pedido;

import java.time.LocalDateTime;

// Patrón Command: cada acción sobre un pedido es un objeto que se puede guardar y deshacer
public interface ComandoPedido {
    void ejecutar();

    void deshacer();

    // Crear un pedido no se deshace: si fue un error, el pedido se cancela y queda en el historial
    boolean sePuedeDeshacer();

    boolean isDeshecho();

    String getDescripcion();

    String getUsuario();

    LocalDateTime getFecha();

    Pedido getPedido();
}
