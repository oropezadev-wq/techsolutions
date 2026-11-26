package pe.idat.techsolutions.pago.externo;

import java.math.BigDecimal;

// Simula Plin: cobra en soles y responde con un texto "OK:codigo" o "ERROR:motivo"
public class PlinApi {

    public String cobrar(String numero, BigDecimal soles) {
        if (numero == null || !numero.matches("9\\d{8}")) {
            return "ERROR:Número no afiliado a Plin";
        }
        if (soles == null || soles.signum() <= 0) {
            return "ERROR:Monto inválido";
        }
        if (soles.compareTo(new BigDecimal("2000")) > 0) {
            return "ERROR:Supera el límite diario de S/ 2000";
        }
        return "OK:PL" + Math.abs((numero + soles).hashCode() % 1000000);
    }
}
