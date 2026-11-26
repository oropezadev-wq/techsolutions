package pe.idat.techsolutions.pago;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.pago.externo.YapeApi;

import java.math.BigDecimal;

@Component
public class YapeAdapter implements PasarelaPago {
    private final YapeApi api = new YapeApi();

    @Override
    public ResultadoPago pagar(BigDecimal montoSoles, String cuenta) {
        long centimos = montoSoles.movePointRight(2).longValue();
        long operacion = api.transferir(cuenta, centimos);
        if (operacion < 0) {
            return ResultadoPago.rechazado("Yape rechazó el pago: el celular debe tener 9 dígitos y empezar con 9");
        }
        return ResultadoPago.aprobado("YP" + operacion);
    }

    @Override
    public String getNombre() {
        return "Yape";
    }

    @Override
    public String getDatoCuenta() {
        return "Celular Yape";
    }
}
