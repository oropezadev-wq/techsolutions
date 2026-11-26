package pe.idat.techsolutions.precio;

import pe.idat.techsolutions.modelo.Producto;

import java.math.BigDecimal;

// Patrón Strategy: cada forma de calcular el precio es una clase
public interface EstrategiaPrecio {
    BigDecimal calcular(Producto producto, int cantidad);

    String getNombre();

    String getDescripcion();
}
