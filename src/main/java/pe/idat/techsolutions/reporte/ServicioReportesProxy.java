package pe.idat.techsolutions.reporte;

import org.springframework.stereotype.Component;
import pe.idat.techsolutions.modelo.Rol;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.repositorio.PedidoRepositorio;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

// Patrón Proxy: controla quién ve el reporte, crea el servicio real solo cuando hace falta
// y guarda en caché los meses ya cerrados, que ya no cambian
@Component
public class ServicioReportesProxy implements ServicioReportes {
    private final PedidoRepositorio pedidos;
    private ServicioReportesReal real;
    private final Map<YearMonth, ReporteFinanciero> cache = new HashMap<>();
    private int consultasAlReal = 0;

    public ServicioReportesProxy(PedidoRepositorio pedidos) {
        this.pedidos = pedidos;
    }

    @Override
    public synchronized ReporteFinanciero generar(Usuario usuario, YearMonth periodo) {
        if (usuario == null) {
            throw new AccesoDenegadoException("Inicie sesión para ver los reportes");
        }
        if (periodo == null) {
            throw new IllegalArgumentException("Elija el mes del reporte");
        }
        ReporteFinanciero reporte = obtener(usuario, periodo);
        if (puedeVerCompleto(usuario)) {
            return reporte;
        }
        return reporte.resumen();
    }

    private ReporteFinanciero obtener(Usuario usuario, YearMonth periodo) {
        boolean mesCerrado = periodo.isBefore(YearMonth.now());
        if (mesCerrado && cache.containsKey(periodo)) {
            return cache.get(periodo);
        }
        if (real == null) {
            real = new ServicioReportesReal(pedidos);
        }
        consultasAlReal++;
        ReporteFinanciero reporte = real.generar(usuario, periodo);
        if (mesCerrado) {
            cache.put(periodo, reporte);
        }
        return reporte;
    }

    private boolean puedeVerCompleto(Usuario usuario) {
        return usuario.tieneRol(Rol.GERENTE, Rol.CONTADOR);
    }

    public synchronized int getConsultasAlReal() {
        return consultasAlReal;
    }

    public synchronized boolean servicioRealCreado() {
        return real != null;
    }
}
