package pe.idat.techsolutions.inventario;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.modelo.Producto;
import pe.idat.techsolutions.modelo.Rol;

@Component
public class AlertaCompras implements ObservadorStock {
    private final BandejaNotificaciones bandeja;

    public AlertaCompras(BandejaNotificaciones bandeja) {
        this.bandeja = bandeja;
    }

    @Override
    public void stockBajo(Producto producto) {
        int faltan = producto.getStockMinimo() - producto.getStock();
        bandeja.agregar(Rol.COMPRAS, "Reponer " + producto.getNombre() + " (" + producto.getCodigo()
                + "): quedan " + producto.getStock() + ", faltan al menos " + faltan + " para llegar al mínimo.");
    }
}
