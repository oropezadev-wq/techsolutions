package pe.idat.techsolutions.precio;

import pe.idat.techsolutions.modelo.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PrecioEstandar implements EstrategiaPrecio {

    @Override
    public BigDecimal calcular(Producto producto, int cantidad) {
        return producto.getPrecioBase().setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNombre() {
        return "ESTANDAR";
    }

    @Override
    public String getDescripcion() {
        return "Precio estándar";
    }
}
