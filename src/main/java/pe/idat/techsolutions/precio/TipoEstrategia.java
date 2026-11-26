package pe.idat.techsolutions.precio;

import java.math.BigDecimal;

// Cada tipo sabe crear su estrategia, así la configuración no necesita if ni switch
public enum TipoEstrategia {
    ESTANDAR("Precio estándar") {
        @Override
        public EstrategiaPrecio crear(BigDecimal porcentaje, boolean temporadaAlta) {
            return new PrecioEstandar();
        }
    },
    DESCUENTO("Precio con descuento porcentual") {
        @Override
        public EstrategiaPrecio crear(BigDecimal porcentaje, boolean temporadaAlta) {
            return new PrecioConDescuento(porcentaje == null ? BigDecimal.ZERO : porcentaje);
        }
    },
    DINAMICO("Precio dinámico (temporada y demanda)") {
        @Override
        public EstrategiaPrecio crear(BigDecimal porcentaje, boolean temporadaAlta) {
            return new PrecioDinamico(temporadaAlta);
        }
    };

    private final String descripcion;

    TipoEstrategia(String descripcion) {
        this.descripcion = descripcion;
    }

    public abstract EstrategiaPrecio crear(BigDecimal porcentaje, boolean temporadaAlta);

    public String getDescripcion() {
        return descripcion;
    }
}
