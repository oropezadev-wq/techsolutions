package pe.idat.techsolutions.precio;

import pe.idat.techsolutions.modelo.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Sube el precio en temporada alta y cuando el producto tiene poco stock (mucha demanda)
public class PrecioDinamico implements EstrategiaPrecio {
    private static final BigDecimal RECARGO_TEMPORADA = new BigDecimal("0.15");
    private static final BigDecimal RECARGO_DEMANDA = new BigDecimal("0.05");
    private static final BigDecimal DESCUENTO_VOLUMEN = new BigDecimal("0.05");

    private final boolean temporadaAlta;

    public PrecioDinamico(boolean temporadaAlta) {
        this.temporadaAlta = temporadaAlta;
    }

    @Override
    public BigDecimal calcular(Producto producto, int cantidad) {
        BigDecimal factor = BigDecimal.ONE;
        if (temporadaAlta) {
            factor = factor.add(RECARGO_TEMPORADA);
        }
        if (producto.isStockBajo()) {
            factor = factor.add(RECARGO_DEMANDA);
        }
        if (cantidad >= 10) {
            factor = factor.subtract(DESCUENTO_VOLUMEN);
        }
        return producto.getPrecioBase().multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isTemporadaAlta() {
        return temporadaAlta;
    }

    @Override
    public String getNombre() {
        return "DINAMICO";
    }

    @Override
    public String getDescripcion() {
        return "Precio dinámico" + (temporadaAlta ? " (temporada alta)" : " (temporada normal)");
    }
}
