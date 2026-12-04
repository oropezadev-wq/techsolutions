package pe.idat.techsolutions.pedido;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Patrón Command: el invocador ejecuta los comandos y los guarda en orden.
// Trabaja con la interfaz ComandoPedido, no con un comando concreto (bajo acoplamiento)
@Component
public class HistorialComandos {
    private final List<ComandoPedido> historial = new ArrayList<>();

    public synchronized void ejecutar(ComandoPedido comando) {
        comando.ejecutar();
        historial.add(comando);
    }

    public synchronized ComandoPedido deshacerUltimo(int numeroPedido) {
        ComandoPedido ultimo = ultimoVigente(numeroPedido);
        if (ultimo == null || !ultimo.sePuedeDeshacer()) {
            throw new IllegalStateException("No hay acciones para deshacer: el registro del pedido no se deshace; si fue un error, cancélelo");
        }
        ultimo.deshacer();
        return ultimo;
    }

    public synchronized boolean hayAccionParaDeshacer(int numeroPedido) {
        ComandoPedido ultimo = ultimoVigente(numeroPedido);
        return ultimo != null && ultimo.sePuedeDeshacer();
    }

    private ComandoPedido ultimoVigente(int numeroPedido) {
        for (int i = historial.size() - 1; i >= 0; i--) {
            ComandoPedido comando = historial.get(i);
            if (comando.getPedido().getNumero() == numeroPedido && !comando.isDeshecho()) {
                return comando;
            }
        }
        return null;
    }

    public synchronized List<ComandoPedido> dePedido(int numeroPedido) {
        List<ComandoPedido> resultado = new ArrayList<>();
        for (ComandoPedido comando : historial) {
            if (comando.getPedido().getNumero() == numeroPedido) {
                resultado.add(comando);
            }
        }
        return resultado;
    }

    public synchronized List<ComandoPedido> listar() {
        return new ArrayList<>(historial);
    }
}
