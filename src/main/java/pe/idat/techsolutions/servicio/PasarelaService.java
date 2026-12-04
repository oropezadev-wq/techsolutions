package pe.idat.techsolutions.servicio;

import org.springframework.stereotype.Service;
import pe.idat.techsolutions.pago.PasarelaPago;
import pe.idat.techsolutions.pago.RegistroPasarelas;

import java.util.List;

// GRASP Alta cohesión: solo se ocupa de qué pasarelas están habilitadas; los precios van en PrecioService
@Service
public class PasarelaService {
    private final RegistroPasarelas pasarelas;

    public PasarelaService(RegistroPasarelas pasarelas) {
        this.pasarelas = pasarelas;
    }

    public void guardarHabilitadas(List<String> habilitadas) {
        for (PasarelaPago pasarela : pasarelas.todas()) {
            if (habilitadas != null && habilitadas.contains(pasarela.getNombre())) {
                pasarelas.habilitar(pasarela.getNombre());
            } else {
                pasarelas.deshabilitar(pasarela.getNombre());
            }
        }
    }

    public List<PasarelaPago> todas() {
        return pasarelas.todas();
    }

    public List<PasarelaPago> habilitadas() {
        return pasarelas.habilitadas();
    }

    public boolean estaHabilitada(String nombre) {
        return pasarelas.estaHabilitada(nombre);
    }
}
