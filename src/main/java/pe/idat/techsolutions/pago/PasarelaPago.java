package pe.idat.techsolutions.pago;

import java.math.BigDecimal;

// Patrón Adapter: interfaz común que usa el sistema para cualquier pasarela
public interface PasarelaPago {
    ResultadoPago pagar(BigDecimal montoSoles, String cuenta);

    String getNombre();

    String getDatoCuenta();
}
