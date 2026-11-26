package pe.idat.techsolutions.repositorio;

import org.springframework.stereotype.Repository;
import pe.idat.techsolutions.modelo.Pedido;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class PedidoRepositorio {
    private final Map<Integer, Pedido> pedidos = new LinkedHashMap<>();
    private int ultimoNumero = 0;

    public synchronized int siguienteNumero() {
        return ++ultimoNumero;
    }

    public synchronized void guardar(Pedido pedido) {
        pedidos.put(pedido.getNumero(), pedido);
    }

    public synchronized void eliminar(int numero) {
        pedidos.remove(numero);
    }

    public synchronized Optional<Pedido> buscar(int numero) {
        return Optional.ofNullable(pedidos.get(numero));
    }

    public synchronized List<Pedido> listar() {
        List<Pedido> lista = new ArrayList<>(pedidos.values());
        lista.sort((a, b) -> b.getFecha().compareTo(a.getFecha()));
        return lista;
    }
}
