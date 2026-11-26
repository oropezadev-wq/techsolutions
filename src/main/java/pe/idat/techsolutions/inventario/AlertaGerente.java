package pe.idat.techsolutions.inventario;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.modelo.Producto;
import pe.idat.techsolutions.modelo.Rol;

@Component
public class AlertaGerente implements ObservadorStock {
    private final BandejaNotificaciones bandeja;

    public AlertaGerente(BandejaNotificaciones bandeja) {
        this.bandeja = bandeja;
    }

    @Override
    public void stockBajo(Producto producto) {
        bandeja.agregar(Rol.GERENTE, producto.getNombre() + " tiene " + producto.getStock()
                + " unidades y su mínimo es " + producto.getStockMinimo() + ". Revise las ventas perdidas.");
    }
}
