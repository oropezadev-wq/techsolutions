package pe.idat.techsolutions.servicio;

import org.springframework.stereotype.Service;
import pe.idat.techsolutions.precio.CalculadoraPrecio;
import pe.idat.techsolutions.precio.EstrategiaPrecio;
import pe.idat.techsolutions.precio.TipoEstrategia;

import java.math.BigDecimal;

// GRASP Alta cohesión: solo se ocupa de la estrategia de precios vigente
@Service
public class PrecioService {
    private final CalculadoraPrecio calculadora;

    public PrecioService(CalculadoraPrecio calculadora) {
        this.calculadora = calculadora;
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
}
