package pe.idat.techsolutions.pedido.estado;

import pe.idat.techsolutions.modelo.Pedido;

import java.math.BigDecimal;

// Estado final de un pedido cobrado: ya no admite cambios ni se puede revertir
public class EstadoPagado implements EstadoPedido {

    @Override
    public void procesar(Pedido pedido) {
        throw new IllegalStateException("El pedido ya fue procesado y cobrado");
    }

    @Override
    public void aplicarDescuento(Pedido pedido, BigDecimal porcentaje) {
        throw new IllegalStateException("No se puede dar descuento a un pedido cobrado");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new IllegalStateException("Un pedido cobrado no se puede cancelar");
    }

    @Override
    public void registrarPago(Pedido pedido, String detallePago) {
        throw new IllegalStateException("El pedido ya está pagado");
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
        return false;
    }

    @Override
    public boolean permiteCobrar() {
        return false;
    }

    @Override
    public boolean permiteDeshacer() {
        return false;
    }

    @Override
    public String getNombre() {
        return "Pagado";
    }
}
