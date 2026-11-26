package pe.idat.techsolutions.servicio;

import org.springframework.stereotype.Service;
import pe.idat.techsolutions.pago.PasarelaPago;
import pe.idat.techsolutions.pago.RegistroPasarelas;
import pe.idat.techsolutions.precio.CalculadoraPrecio;
import pe.idat.techsolutions.precio.EstrategiaPrecio;
import pe.idat.techsolutions.precio.TipoEstrategia;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ConfiguracionService {
    private final RegistroPasarelas pasarelas;
    private final CalculadoraPrecio calculadora;

    public ConfiguracionService(RegistroPasarelas pasarelas, CalculadoraPrecio calculadora) {
        this.pasarelas = pasarelas;
        this.calculadora = calculadora;
    }

    public void guardarPasarelas(List<String> habilitadas) {
        for (PasarelaPago pasarela : pasarelas.todas()) {
            if (habilitadas != null && habilitadas.contains(pasarela.getNombre())) {
                pasarelas.habilitar(pasarela.getNombre());
            } else {
                pasarelas.deshabilitar(pasarela.getNombre());
            }
        }
    }

    public void cambiarEstrategia(TipoEstrategia tipo, BigDecimal porcentaje, boolean temporadaAlta) {
        if (tipo == null) {
            throw new IllegalArgumentException("Elija una estrategia de precios");
        }
        calculadora.setEstrategia(tipo.crear(porcentaje, temporadaAlta));
    }

    public EstrategiaPrecio estrategiaActual() {
        return calculadora.getEstrategia();
    }

    public List<PasarelaPago> todasLasPasarelas() {
        return pasarelas.todas();
    }

    public List<PasarelaPago> pasarelasHabilitadas() {
        return pasarelas.habilitadas();
    }

    public boolean estaHabilitada(String nombre) {
        return pasarelas.estaHabilitada(nombre);
    }
}
