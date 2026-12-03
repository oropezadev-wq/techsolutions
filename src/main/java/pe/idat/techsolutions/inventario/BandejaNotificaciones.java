package pe.idat.techsolutions.inventario;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.modelo.Rol;

import java.util.ArrayList;
import java.util.List;

@Component
public class BandejaNotificaciones {
    private final List<Notificacion> notificaciones = new ArrayList<>();

    // GRASP Creador: la bandeja guarda las notificaciones, por eso es quien las crea
    public synchronized void agregar(Rol rol, String mensaje) {
        notificaciones.add(0, new Notificacion(rol, mensaje));
    }

    public synchronized List<Notificacion> deRol(Rol rol) {
        List<Notificacion> resultado = new ArrayList<>();
        for (Notificacion n : notificaciones) {
            if (n.getRol() == rol) {
                resultado.add(n);
            }
        }
        return resultado;
    }
}
