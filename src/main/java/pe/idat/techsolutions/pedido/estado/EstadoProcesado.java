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
        if (pedido.isPagado()) {
            throw new IllegalStateException("El pedido ya está pagado; use Deshacer si el cobro fue un error");
        }
        pedido.reponerStock();
        pedido.cambiarEstado(new EstadoCancelado());
    }

    @Override
    public void registrarPago(Pedido pedido, String detallePago) {
        if (pedido.isPagado()) {
            throw new IllegalStateException("El pedido ya está pagado");
        }
        pedido.setPago(detallePago);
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
    public boolean permiteCancelar(Pedido pedido) {
        return !pedido.isPagado();
    }

    @Override
    public boolean permiteCobrar(Pedido pedido) {
        return !pedido.isPagado();
    }

    @Override
    public String getNombre() {
        return "Procesado";
    }
}
