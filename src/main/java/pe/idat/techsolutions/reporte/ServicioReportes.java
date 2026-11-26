package pe.idat.techsolutions.reporte;

import pe.idat.techsolutions.modelo.Usuario;

import java.time.YearMonth;

// Patrón Proxy: el proxy y el servicio real comparten esta interfaz
public interface ServicioReportes {
    ReporteFinanciero generar(Usuario usuario, YearMonth periodo);
}
