package pe.idat.techsolutions.repositorio;

import org.springframework.stereotype.Repository;
import pe.idat.techsolutions.modelo.Producto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ProductoRepositorio {
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    public synchronized void guardar(Producto producto) {
        productos.put(producto.getCodigo(), producto);
    }

    public synchronized Optional<Producto> buscar(String codigo) {
        return Optional.ofNullable(productos.get(codigo));
    }

    public synchronized List<Producto> listar() {
        return new ArrayList<>(productos.values());
    }
}
