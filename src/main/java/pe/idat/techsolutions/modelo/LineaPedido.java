package pe.idat.techsolutions.modelo;

import java.math.BigDecimal;

public class LineaPedido {
    private final Producto producto;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    public LineaPedido(Producto producto, int cantidad, BigDecimal precioUnitario) {
        if (producto == null) {
            throw new IllegalArgumentException("Elija un producto");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }
}
