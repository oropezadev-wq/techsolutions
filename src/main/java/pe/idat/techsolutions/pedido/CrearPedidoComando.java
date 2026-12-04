package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.repositorio.PedidoRepositorio;

public class CrearPedidoComando extends ComandoBase {
    private final PedidoRepositorio repositorio;

    public CrearPedidoComando(Pedido pedido, String usuario, PedidoRepositorio repositorio) {
        super(pedido, usuario);
        this.repositorio = repositorio;
    }

    @Override
    protected void accion() {
        repositorio.guardar(pedido);
    }

    // Un pedido registrado no se borra (baja lógica): si fue un error, se cancela
    @Override
    public boolean sePuedeDeshacer() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return "Crear pedido para " + pedido.getCliente();
    }
}
