package pe.idat.techsolutions.pago;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.pago.externo.PagoEfectivoApi;

import java.math.BigDecimal;

// Pasarela agregada sin tocar ninguna otra clase: el registro y la pantalla de pasarelas la toman solos
@Component
public class PagoEfectivoAdapter implements PasarelaPago {
    private final PagoEfectivoApi api = new PagoEfectivoApi();

    @Override
    public ResultadoPago pagar(BigDecimal montoSoles, String cuenta) {
        Integer cip = api.generarCip(montoSoles.doubleValue(), cuenta);
        if (cip == null) {
            return ResultadoPago.rechazado("PagoEfectivo rechazó el pago: ingrese un correo válido");
        }
        return ResultadoPago.aprobado("CIP " + cip);
    }

    @Override
    public String getNombre() {
        return "PagoEfectivo";
    }

    @Override
    public String getDatoCuenta() {
        return "Correo del cliente";
    }
}
