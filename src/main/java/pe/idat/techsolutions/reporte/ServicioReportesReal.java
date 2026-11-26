package pe.idat.techsolutions.reporte;

import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.repositorio.PedidoRepositorio;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Arma el reporte con todos los datos; no revisa permisos (de eso se encarga el proxy)
public class ServicioReportesReal implements ServicioReportes {
    private final PedidoRepositorio pedidos;

    public ServicioReportesReal(PedidoRepositorio pedidos) {
        this.pedidos = pedidos;
    }

    @Override
    public ReporteFinanciero generar(Usuario usuario, YearMonth periodo) {
        List<Pedido> delMes = new ArrayList<>();
        BigDecimal brutas = BigDecimal.ZERO;
        BigDecimal descuentos = BigDecimal.ZERO;
        BigDecimal porCobrar = BigDecimal.ZERO;
        Map<String, BigDecimal> porPasarela = new TreeMap<>();

        for (Pedido pedido : pedidos.listar()) {
            boolean esDelMes = YearMonth.from(pedido.getFecha()).equals(periodo);
            if (!esDelMes || !pedido.getEstado().descuentaStock()) {
                continue;
            }
            delMes.add(pedido);
            brutas = brutas.add(pedido.getSubtotal());
            descuentos = descuentos.add(pedido.getMontoDescuento());
            if (pedido.isPagado()) {
                String pasarela = pedido.getPago().split(" ")[0];
                porPasarela.merge(pasarela, pedido.getTotal(), BigDecimal::add);
            } else {
                porCobrar = porCobrar.add(pedido.getTotal());
            }
        }
        return new ReporteFinanciero(periodo, true, delMes.size(), brutas, descuentos, brutas.subtract(descuentos),
                porCobrar, porPasarela, delMes);
    }
}
