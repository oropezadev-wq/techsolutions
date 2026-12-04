package pe.idat.techsolutions.pedido.estado;

import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.precio.DescuentosPermitidos;

import java.math.BigDecimal;

public class EstadoCreado implements EstadoPedido {

    @Override
    public void procesar(Pedido pedido) {
        pedido.descontarStock();
        pedido.cambiarEstado(new EstadoProcesado());
    }

    @Override
    public void aplicarDescuento(Pedido pedido, BigDecimal porcentaje) {
        DescuentosPermitidos.validar(porcentaje);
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
    public boolean permiteCancelar() {
        return true;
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
        return "Creado";
    }
}
