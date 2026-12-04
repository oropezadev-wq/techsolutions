package pe.idat.techsolutions.pedido.estado;

import pe.idat.techsolutions.modelo.Pedido;

import java.math.BigDecimal;

public class EstadoCancelado implements EstadoPedido {

    @Override
    public void procesar(Pedido pedido) {
        throw new IllegalStateException("Un pedido cancelado no se puede procesar");
    }

    @Override
    public void aplicarDescuento(Pedido pedido, BigDecimal porcentaje) {
        throw new IllegalStateException("Un pedido cancelado no admite cambios");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new IllegalStateException("El pedido ya está cancelado");
    }

    @Override
    public void registrarPago(Pedido pedido, String detallePago) {
        throw new IllegalStateException("No se puede cobrar un pedido cancelado");
    }

    @Override
    public boolean descuentaStock() {
        return false;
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
        return false;
    }

    @Override
    public boolean permiteCobrar() {
        return false;
    }

    @Override
    public boolean permiteDeshacer() {
        return true;
    }

    @Override
    public String getNombre() {
        return "Cancelado";
    }
}
