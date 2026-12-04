package pe.idat.techsolutions.servicio;

import org.springframework.stereotype.Service;
import pe.idat.techsolutions.catalogo.Catalogo;
import pe.idat.techsolutions.inventario.ObservadorStock;
import pe.idat.techsolutions.modelo.Producto;
import pe.idat.techsolutions.repositorio.ProductoRepositorio;

import java.util.List;

// GRASP Bajo acoplamiento: avisa a una lista de ObservadorStock sin conocer quién la forma
@Service
public class ProductoService {
    private final ProductoRepositorio repositorio;
    private final List<ObservadorStock> observadores;

    public ProductoService(ProductoRepositorio repositorio, List<ObservadorStock> observadores) {
        this.repositorio = repositorio;
        this.observadores = observadores;
    }

    public void registrar(Producto producto) {
        if (repositorio.buscar(producto.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto con el código " + producto.getCodigo());
        }
        for (ObservadorStock observador : observadores) {
            producto.agregarObservador(observador);
        }
        repositorio.guardar(producto);
    }

    public Producto buscar(String codigo) {
        return repositorio.buscar(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe el producto " + codigo));
    }

    public List<Producto> listar() {
        return repositorio.listar();
    }

    public Catalogo catalogo() {
        return new Catalogo(repositorio.listar());
    }

    public void cambiarStockMinimo(String codigo, int stockMinimo) {
        buscar(codigo).setStockMinimo(stockMinimo);
    }

    public void reponer(String codigo, int cantidad) {
        buscar(codigo).reponerStock(cantidad);
    }
}
