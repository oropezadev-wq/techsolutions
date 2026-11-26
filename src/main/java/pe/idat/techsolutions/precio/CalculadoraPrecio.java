package pe.idat.techsolutions.precio;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.modelo.Producto;

import java.math.BigDecimal;

// Contexto del Strategy: usa la estrategia que eligió el administrador
@Component
public class CalculadoraPrecio {
    private EstrategiaPrecio estrategia = new PrecioEstandar();

    public synchronized void setEstrategia(EstrategiaPrecio estrategia) {
        if (estrategia == null) {
            throw new IllegalArgumentException("Elija una estrategia de precios");
        }
        this.estrategia = estrategia;
    }

    public synchronized EstrategiaPrecio getEstrategia() {
        return estrategia;
    }

    public synchronized BigDecimal precioDe(Producto producto, int cantidad) {
        return estrategia.calcular(producto, cantidad);
    }
}
