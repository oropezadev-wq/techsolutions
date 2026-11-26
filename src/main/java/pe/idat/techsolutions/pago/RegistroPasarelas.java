package pe.idat.techsolutions.pago;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Recibe todas las pasarelas que existan: una nueva solo necesita su adaptador
@Component
public class RegistroPasarelas {
    private final Map<String, PasarelaPago> pasarelas = new LinkedHashMap<>();
    private final Set<String> deshabilitadas = new HashSet<>();

    public RegistroPasarelas(List<PasarelaPago> disponibles) {
        for (PasarelaPago pasarela : disponibles) {
            pasarelas.put(pasarela.getNombre(), pasarela);
        }
    }

    public synchronized void habilitar(String nombre) {
        validarQueExiste(nombre);
        deshabilitadas.remove(nombre);
    }

    public synchronized void deshabilitar(String nombre) {
        validarQueExiste(nombre);
        deshabilitadas.add(nombre);
    }

    public synchronized boolean estaHabilitada(String nombre) {
        return pasarelas.containsKey(nombre) && !deshabilitadas.contains(nombre);
    }

    public synchronized PasarelaPago obtener(String nombre) {
        validarQueExiste(nombre);
        if (!estaHabilitada(nombre)) {
            throw new IllegalStateException("La pasarela " + nombre + " está deshabilitada");
        }
        return pasarelas.get(nombre);
    }

    public synchronized List<PasarelaPago> todas() {
        return new ArrayList<>(pasarelas.values());
    }

    public synchronized List<PasarelaPago> habilitadas() {
        List<PasarelaPago> lista = new ArrayList<>();
        for (PasarelaPago pasarela : pasarelas.values()) {
            if (!deshabilitadas.contains(pasarela.getNombre())) {
                lista.add(pasarela);
            }
        }
        return lista;
    }

    private void validarQueExiste(String nombre) {
        if (!pasarelas.containsKey(nombre)) {
            throw new IllegalArgumentException("No existe la pasarela " + nombre);
        }
    }
}
