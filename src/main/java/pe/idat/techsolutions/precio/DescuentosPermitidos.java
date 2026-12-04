package pe.idat.techsolutions.precio;

import java.math.BigDecimal;
import java.util.List;

// El descuento es un dato sensible: se elige de esta lista en las pantallas y el servidor rechaza cualquier otro valor
public final class DescuentosPermitidos {
    public static final List<Integer> VALORES = List.of(5, 10, 15, 20, 25, 30);

    private DescuentosPermitidos() {
    }

    public static void validar(BigDecimal porcentaje) {
        boolean enLaLista = porcentaje != null
                && porcentaje.stripTrailingZeros().scale() <= 0
                && VALORES.contains(porcentaje.intValue());
        if (!enLaLista) {
            throw new IllegalArgumentException("El descuento debe ser 5 %, 10 %, 15 %, 20 %, 25 % o 30 %");
        }
    }
}
