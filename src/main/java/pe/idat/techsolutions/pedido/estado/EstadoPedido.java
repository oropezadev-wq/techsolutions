package pe.idat.techsolutions.pedido.estado;

import pe.idat.techsolutions.modelo.Pedido;

import java.math.BigDecimal;

// Patrón State: cada estado decide qué acciones permite
public interface EstadoPedido {
    void procesar(Pedido pedido);

    void aplicarDescuento(Pedido pedido, BigDecimal porcentaje);

    void cancelar(Pedido pedido);

    void registrarPago(Pedido pedido, String detallePago);

    boolean descuentaStock();

    String getNombre();
}
