package pe.idat.techsolutions.modelo;

public class Usuario {
    private final String usuario;
    private final String clave;
    private final String nombre;
    private final Rol rol;

    public Usuario(String usuario, String clave, String nombre, Rol rol) {
        if (usuario == null || usuario.isBlank() || rol == null) {
            throw new IllegalArgumentException("El usuario necesita un nombre de acceso y un rol");
        }
        this.usuario = usuario;
        this.clave = clave;
        this.nombre = nombre;
        this.rol = rol;
    }

    public boolean claveCorrecta(String claveIngresada) {
        return clave != null && clave.equals(claveIngresada);
    }

    public boolean tieneRol(Rol... roles) {
        for (Rol r : roles) {
            if (rol == r) {
                return true;
            }
        }
        return false;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public Rol getRol() {
        return rol;
    }
}
