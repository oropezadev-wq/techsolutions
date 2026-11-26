package pe.idat.techsolutions.inventario;

import pe.idat.techsolutions.modelo.Rol;

import java.time.LocalDateTime;

public class Notificacion {
    private final Rol rol;
    private final String mensaje;
    private final LocalDateTime fecha;

    public Notificacion(Rol rol, String mensaje) {
        this.rol = rol;
        this.mensaje = mensaje;
        this.fecha = LocalDateTime.now();
    }

    public Rol getRol() {
        return rol;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
