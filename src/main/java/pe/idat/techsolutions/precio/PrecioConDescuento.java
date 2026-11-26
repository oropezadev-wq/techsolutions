package pe.idat.techsolutions.precio;

import pe.idat.techsolutions.modelo.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PrecioConDescuento implements EstrategiaPrecio {
    private final BigDecimal porcentaje;

    public PrecioConDescuento(BigDecimal porcentaje) {
        if (porcentaje == null || porcentaje.signum() < 0 || porcentaje.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 % y 90 %");
        }
        this.porcentaje = porcentaje;
    }

    @Override
    public BigDecimal calcular(Producto producto, int cantidad) {
        BigDecimal factor = BigDecimal.valueOf(100).subtract(porcentaje).divide(BigDecimal.valueOf(100));
        return producto.getPrecioBase().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPorcentaje() {
        return porcentaje;
    }

    @Override
    public String getNombre() {
        return "DESCUENTO";
    }

    @Override
    public String getDescripcion() {
        return "Descuento de " + porcentaje.stripTrailingZeros().toPlainString() + " %";
    }
}
