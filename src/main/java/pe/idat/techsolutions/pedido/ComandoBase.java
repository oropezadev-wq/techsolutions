package pe.idat.techsolutions.pedido;

import pe.idat.techsolutions.modelo.Pedido;

import java.time.LocalDateTime;

// Antes de ejecutar guarda un memento; deshacer lo restaura
public abstract class ComandoBase implements ComandoPedido {
    protected final Pedido pedido;
    private final String usuario;
    private PedidoMemento respaldo;
    private LocalDateTime fecha;
    private boolean deshecho;

    protected ComandoBase(Pedido pedido, String usuario) {
        if (pedido == null) {
            throw new IllegalArgumentException("El comando necesita un pedido");
        }
        this.pedido = pedido;
        this.usuario = usuario;
    }

    @Override
    public void ejecutar() {
        respaldo = pedido.guardar();
        accion();
        fecha = LocalDateTime.now();
    }

    protected abstract void accion();

    @Override
    public boolean sePuedeDeshacer() {
        return true;
    }

    @Override
    public void deshacer() {
        if (!sePuedeDeshacer() || respaldo == null || deshecho) {
            throw new IllegalStateException("Esta acción no se puede deshacer");
        }
        pedido.restaurar(respaldo);
        deshecho = true;
    }

    @Override
    public Pedido getPedido() {
        return pedido;
    }

    @Override
    public String getUsuario() {
        return usuario;
    }

    @Override
    public LocalDateTime getFecha() {
        return fecha;
    }

    @Override
    public boolean isDeshecho() {
        return deshecho;
    }
}
