package pe.idat.techsolutions.reporte;

import pe.idat.techsolutions.modelo.Pedido;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class ReporteFinanciero {
    private final YearMonth periodo;
    private final boolean completo;
    private final int cantidadPedidos;
    private final BigDecimal ventasBrutas;
    private final BigDecimal descuentos;
    private final BigDecimal ventasNetas;
    private final BigDecimal porCobrar;
    private final Map<String, BigDecimal> cobradoPorPasarela;
    private final List<Pedido> detalle;

    public ReporteFinanciero(YearMonth periodo, boolean completo, int cantidadPedidos, BigDecimal ventasBrutas,
                             BigDecimal descuentos, BigDecimal ventasNetas, BigDecimal porCobrar,
                             Map<String, BigDecimal> cobradoPorPasarela, List<Pedido> detalle) {
        this.periodo = periodo;
        this.completo = completo;
        this.cantidadPedidos = cantidadPedidos;
        this.ventasBrutas = ventasBrutas;
        this.descuentos = descuentos;
        this.ventasNetas = ventasNetas;
        this.porCobrar = porCobrar;
        this.cobradoPorPasarela = Map.copyOf(cobradoPorPasarela);
        this.detalle = List.copyOf(detalle);
    }

    // Versión sin datos sensibles para los roles que no son Gerente ni Contador
    public ReporteFinanciero resumen() {
        return new ReporteFinanciero(periodo, false, cantidadPedidos, ventasNetas, BigDecimal.ZERO, ventasNetas,
                BigDecimal.ZERO, Map.of(), List.of());
    }

    public YearMonth getPeriodo() {
        return periodo;
    }

    public boolean isCompleto() {
        return completo;
    }

    public int getCantidadPedidos() {
        return cantidadPedidos;
    }

    public BigDecimal getVentasBrutas() {
        return ventasBrutas;
    }

    public BigDecimal getDescuentos() {
        return descuentos;
    }

    public BigDecimal getVentasNetas() {
        return ventasNetas;
    }

    public BigDecimal getPorCobrar() {
        return porCobrar;
    }

    public Map<String, BigDecimal> getCobradoPorPasarela() {
        return cobradoPorPasarela;
    }

    public List<Pedido> getDetalle() {
        return detalle;
    }
}
