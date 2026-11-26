package pe.idat.techsolutions.pedido;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Patrón Command: el invocador ejecuta los comandos y los guarda en orden
@Component
public class HistorialComandos {
    private final List<ComandoBase> historial = new ArrayList<>();

    public synchronized void ejecutar(ComandoBase comando) {
        comando.ejecutar();
        historial.add(comando);
    }

    public synchronized ComandoBase deshacerUltimo(int numeroPedido) {
        for (int i = historial.size() - 1; i >= 0; i--) {
            ComandoBase comando = historial.get(i);
            if (comando.getPedido().getNumero() == numeroPedido && !comando.isDeshecho()) {
                comando.deshacer();
                return comando;
            }
        }
        throw new IllegalStateException("No hay acciones para deshacer en este pedido");
    }

    public synchronized List<ComandoBase> dePedido(int numeroPedido) {
        List<ComandoBase> resultado = new ArrayList<>();
        for (ComandoBase comando : historial) {
            if (comando.getPedido().getNumero() == numeroPedido) {
                resultado.add(comando);
            }
        }
        return resultado;
    }

    public synchronized List<ComandoBase> listar() {
        return new ArrayList<>(historial);
    }
}
