package pe.idat.techsolutions.repositorio;

import org.springframework.stereotype.Repository;
import pe.idat.techsolutions.modelo.Usuario;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class UsuarioRepositorio {
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();

    public synchronized void guardar(Usuario usuario) {
        usuarios.put(usuario.getUsuario(), usuario);
    }

    public synchronized Optional<Usuario> buscar(String usuario) {
        return Optional.ofNullable(usuarios.get(usuario));
    }
}
