package pe.idat.techsolutions.pago;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.pago.externo.PlinApi;

import java.math.BigDecimal;

@Component
public class PlinAdapter implements PasarelaPago {
    private final PlinApi api = new PlinApi();

    @Override
    public ResultadoPago pagar(BigDecimal montoSoles, String cuenta) {
        String respuesta = api.cobrar(cuenta, montoSoles);
        if (respuesta.startsWith("OK:")) {
            return ResultadoPago.aprobado(respuesta.substring(3));
        }
        return ResultadoPago.rechazado("Plin rechazó el pago: " + respuesta.substring(6));
    }

    @Override
    public String getNombre() {
        return "Plin";
    }

    @Override
    public String getDatoCuenta() {
        return "Celular Plin";
    }
}
