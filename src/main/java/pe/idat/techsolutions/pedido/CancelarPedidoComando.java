package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.Pedido;

public class CancelarPedidoComando extends ComandoBase {

    public CancelarPedidoComando(Pedido pedido, String usuario) {
        super(pedido, usuario);
    }

    @Override
    protected void accion() {
        pedido.cancelar();
    }

    @Override
    public String getDescripcion() {
        return "Cancelar pedido";
    }
}
