package pe.idat.techsolutions.modelo;

import pe.idat.techsolutions.pedido.PedidoMemento;
import pe.idat.techsolutions.pedido.estado.EstadoCreado;
import pe.idat.techsolutions.pedido.estado.EstadoPedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Patrón State: las acciones se delegan al estado actual del pedido (GRASP Polimorfismo: cada estado responde a su manera)
// Patrón Memento: el pedido crea y restaura copias de su propio estado
public class Pedido {
    private final int numero;
    private final String cliente;
    private final String vendedor;
    private final LocalDateTime fecha;
    private EstadoPedido estado = new EstadoCreado();
    private List<LineaPedido> lineas = new ArrayList<>();
    private BigDecimal descuento = BigDecimal.ZERO;
    private String pago;

    public Pedido(int numero, String cliente, String vendedor, LocalDateTime fecha, List<LineaPedido> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto");
        }
        this.numero = numero;
        this.cliente = (cliente == null || cliente.isBlank()) ? "Cliente general" : cliente.trim();
        this.vendedor = vendedor;
        this.fecha = fecha;
        this.lineas.addAll(lineas);
    }

    public void procesar() {
        estado.procesar(this);
    }

    public void aplicarDescuento(BigDecimal porcentaje) {
        estado.aplicarDescuento(this, porcentaje);
    }

    public void cancelar() {
        estado.cancelar(this);
    }

    public void registrarPago(String detallePago) {
        estado.registrarPago(this, detallePago);
    }

    public void cambiarEstado(EstadoPedido nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public void setPago(String pago) {
        this.pago = pago;
    }

    public void descontarStock() {
        for (LineaPedido linea : lineas) {
            if (linea.getCantidad() > linea.getProducto().getStock()) {
                throw new IllegalArgumentException("No hay stock suficiente de " + linea.getProducto().getNombre());
            }
        }
        for (LineaPedido linea : lineas) {
            linea.getProducto().descontarStock(linea.getCantidad());
        }
    }

    public void reponerStock() {
        for (LineaPedido linea : lineas) {
            linea.getProducto().reponerStock(linea.getCantidad());
        }
    }

    // GRASP Creador: el pedido tiene todos los datos de su estado, por eso él crea su memento
    public PedidoMemento guardar() {
        return new PedidoMemento(estado, lineas, descuento, pago);
    }

    public void restaurar(PedidoMemento memento) {
        // Primero el stock, que puede fallar; así, si falla, el pedido queda como estaba
        boolean teniaStockDescontado = estado.descuentaStock();
        boolean tendraStockDescontado = memento.getEstado().descuentaStock();
        if (teniaStockDescontado && !tendraStockDescontado) {
            reponerStock();
        } else if (!teniaStockDescontado && tendraStockDescontado) {
            descontarStock();
        }
        this.estado = memento.getEstado();
        this.lineas = new ArrayList<>(memento.getLineas());
        this.descuento = memento.getDescuento();
        this.pago = memento.getPago();
    }

    // GRASP Experto en información: el pedido conoce sus líneas, por eso calcula su propio total
    public BigDecimal getSubtotal() {
        BigDecimal suma = BigDecimal.ZERO;
        for (LineaPedido linea : lineas) {
            suma = suma.add(linea.getSubtotal());
        }
        return suma.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontoDescuento() {
        return getSubtotal().multiply(descuento).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotal() {
        return getSubtotal().subtract(getMontoDescuento());
    }

    public boolean isPagado() {
        return pago != null;
    }

    public int getNumero() {
        return numero;
    }

    public String getCodigo() {
        return String.format("P-%05d", numero);
    }

    public String getCliente() {
        return cliente;
    }

    public String getVendedor() {
        return vendedor;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public List<LineaPedido> getLineas() {
        return List.copyOf(lineas);
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public String getPago() {
        return pago;
    }
}
