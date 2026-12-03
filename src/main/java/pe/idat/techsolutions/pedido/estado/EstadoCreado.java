package pe.idat.techsolutions.pedido.estado;

import pe.idat.techsolutions.modelo.Pedido;

import java.math.BigDecimal;

public class EstadoCreado implements EstadoPedido {

    @Override
    public void procesar(Pedido pedido) {
        pedido.descontarStock();
        pedido.cambiarEstado(new EstadoProcesado());
    }

    @Override
    public void aplicarDescuento(Pedido pedido, BigDecimal porcentaje) {
        if (porcentaje == null || porcentaje.signum() < 0 || porcentaje.compareTo(BigDecimal.valueOf(50)) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 % y 50 %");
        }
        pedido.setDescuento(porcentaje);
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.cambiarEstado(new EstadoCancelado());
    }

    @Override
    public void registrarPago(Pedido pedido, String detallePago) {
        throw new IllegalStateException("Primero procese el pedido para poder cobrarlo");
    }

    @Override
    public boolean descuentaStock() {
        return false;
    }

    @Override
    public boolean permiteProcesar() {
        return true;
    }

    @Override
    public boolean permiteDescuento() {
        return true;
    }

    @Override
    public boolean permiteCancelar(Pedido pedido) {
        return true;
    }

    @Override
    public boolean permiteCobrar(Pedido pedido) {
        return false;
    }

    @Override
    public String getNombre() {
        return "Creado";
    }
}
