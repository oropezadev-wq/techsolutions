package pe.idat.techsolutions.pedido.estado;

import pe.idat.techsolutions.modelo.Pedido;

import java.math.BigDecimal;

public class EstadoProcesado implements EstadoPedido {

    @Override
    public void procesar(Pedido pedido) {
        throw new IllegalStateException("El pedido ya fue procesado");
    }

    @Override
    public void aplicarDescuento(Pedido pedido, BigDecimal porcentaje) {
        throw new IllegalStateException("No se puede dar descuento a un pedido procesado");
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.reponerStock();
        pedido.cambiarEstado(new EstadoCancelado());
    }

    @Override
    public void registrarPago(Pedido pedido, String detallePago) {
        pedido.setPago(detallePago);
        pedido.cambiarEstado(new EstadoPagado());
    }

    @Override
    public boolean descuentaStock() {
        return true;
    }

    @Override
    public boolean permiteProcesar() {
        return false;
    }

    @Override
    public boolean permiteDescuento() {
        return false;
    }

    @Override
    public boolean permiteCancelar() {
        return true;
    }

    @Override
    public boolean permiteCobrar() {
        return true;
    }

    @Override
    public boolean permiteDeshacer() {
        return true;
    }

    @Override
    public String getNombre() {
        return "Procesado";
    }
}
