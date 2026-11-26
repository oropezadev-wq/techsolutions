package pe.idat.techsolutions.pago;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.pago.externo.PayPalApi;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PayPalAdapter implements PasarelaPago {
    private static final BigDecimal TIPO_CAMBIO = new BigDecimal("3.75");
    private final PayPalApi api = new PayPalApi();

    @Override
    public ResultadoPago pagar(BigDecimal montoSoles, String cuenta) {
        double dolares = montoSoles.divide(TIPO_CAMBIO, 2, RoundingMode.HALF_UP).doubleValue();
        String id = api.sendPayment(dolares, cuenta);
        if (id == null) {
            return ResultadoPago.rechazado("PayPal rechazó el pago: revise el correo");
        }
        return ResultadoPago.aprobado(id);
    }

    @Override
    public String getNombre() {
        return "PayPal";
    }

    @Override
    public String getDatoCuenta() {
        return "Correo de PayPal";
    }
}
