package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.Pedido;

public class ProcesarPedidoComando extends ComandoBase {

    public ProcesarPedidoComando(Pedido pedido, String usuario) {
        super(pedido, usuario);
    }

    @Override
    protected void accion() {
        pedido.procesar();
    }

    @Override
    public String getDescripcion() {
        return "Procesar pedido (descuenta stock)";
    }
}
