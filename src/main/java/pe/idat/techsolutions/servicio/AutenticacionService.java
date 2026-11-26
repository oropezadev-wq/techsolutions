package pe.idat.techsolutions.servicio;

import org.springframework.stereotype.Service;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.repositorio.UsuarioRepositorio;

@Service
public class AutenticacionService {
    private final UsuarioRepositorio usuarios;

    public AutenticacionService(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    public Usuario iniciarSesion(String usuario, String clave) {
        String nombre = usuario == null ? "" : usuario.trim().toLowerCase();
        return usuarios.buscar(nombre)
                .filter(u -> u.claveCorrecta(clave))
                .orElseThrow(() -> new IllegalArgumentException("Usuario o contraseña incorrectos"));
    }
}
