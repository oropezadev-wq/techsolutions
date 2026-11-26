package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.LineaPedido;
import pe.idat.techsolutions.pedido.estado.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Patrón Memento: copia del pedido en un momento; no se puede modificar
public final class PedidoMemento {
    private final EstadoPedido estado;
    private final List<LineaPedido> lineas;
    private final BigDecimal descuento;
    private final String pago;
    private final LocalDateTime fecha;

    public PedidoMemento(EstadoPedido estado, List<LineaPedido> lineas, BigDecimal descuento, String pago) {
        this.estado = estado;
        this.lineas = List.copyOf(lineas);
        this.descuento = descuento;
        this.pago = pago;
        this.fecha = LocalDateTime.now();
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public List<LineaPedido> getLineas() {
        return lineas;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public String getPago() {
        return pago;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
