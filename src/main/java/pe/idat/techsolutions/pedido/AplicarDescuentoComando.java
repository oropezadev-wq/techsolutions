package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.Pedido;

import java.math.BigDecimal;

public class AplicarDescuentoComando extends ComandoBase {
    private final BigDecimal porcentaje;

    public AplicarDescuentoComando(Pedido pedido, String usuario, BigDecimal porcentaje) {
        super(pedido, usuario);
        this.porcentaje = porcentaje;
    }

    @Override
    protected void accion() {
        pedido.aplicarDescuento(porcentaje);
    }

    @Override
    public String getDescripcion() {
        return "Aplicar descuento de " + porcentaje.stripTrailingZeros().toPlainString() + " %";
    }
}
