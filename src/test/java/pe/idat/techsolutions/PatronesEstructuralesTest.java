package pe.idat.techsolutions;

import org.junit.jupiter.api.Test;
import pe.idat.techsolutions.modelo.LineaPedido;
import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.modelo.Producto;
import pe.idat.techsolutions.modelo.Rol;
import pe.idat.techsolutions.modelo.Usuario;
import pe.idat.techsolutions.pago.PagoEfectivoAdapter;
import pe.idat.techsolutions.pago.PasarelaPago;
import pe.idat.techsolutions.pago.PayPalAdapter;
import pe.idat.techsolutions.pago.PlinAdapter;
import pe.idat.techsolutions.pago.RegistroPasarelas;
import pe.idat.techsolutions.pago.ResultadoPago;
import pe.idat.techsolutions.pago.YapeAdapter;
import pe.idat.techsolutions.reporte.AccesoDenegadoException;
import pe.idat.techsolutions.reporte.ReporteFinanciero;
import pe.idat.techsolutions.reporte.ServicioReportesProxy;
import pe.idat.techsolutions.repositorio.PedidoRepositorio;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatronesEstructuralesTest {

    // Adapter

    @Test
    void cadaAdaptadorTraduceSuPasarelaALaMismaInterfaz() {
        BigDecimal monto = new BigDecimal("150.00");
        assertTrue(new YapeAdapter().pagar(monto, "987654321").isAprobado());
        assertTrue(new PlinAdapter().pagar(monto, "912345678").isAprobado());
        assertTrue(new PayPalAdapter().pagar(monto, "cliente@empresa.pe").isAprobado());
    }

    @Test
    void elAdaptadorConvierteElErrorDeLaPasarelaEnUnRechazo() {
        ResultadoPago resultado = new PlinAdapter().pagar(new BigDecimal("2500"), "912345678");
        assertFalse(resultado.isAprobado());
        assertTrue(resultado.getMensaje().contains("límite"));
        assertFalse(new YapeAdapter().pagar(BigDecimal.TEN, "12345").isAprobado());
    }

    @Test
    void unaPasarelaDeshabilitadaNoSePuedeUsar() {
        RegistroPasarelas registro = new RegistroPasarelas(List.of(new YapeAdapter(), new PlinAdapter()));
        registro.deshabilitar("Yape");
        assertThrows(IllegalStateException.class, () -> registro.obtener("Yape"));
        assertEquals(1, registro.habilitadas().size());
        registro.habilitar("Yape");
        assertEquals("Yape", registro.obtener("Yape").getNombre());
    }

    @Test
    void unaPasarelaNuevaSeAgregaSinCambiarElRegistro() {
        PasarelaPago tarjeta = new PasarelaPago() {
            public ResultadoPago pagar(BigDecimal montoSoles, String cuenta) {
                return ResultadoPago.aprobado("TJ-1");
            }

            public String getNombre() {
                return "Tarjeta";
            }

            public String getDatoCuenta() {
                return "Número de tarjeta";
            }
        };
        RegistroPasarelas registro = new RegistroPasarelas(List.of(new YapeAdapter(), tarjeta));
        assertEquals("TJ-1", registro.obtener("Tarjeta").pagar(BigDecimal.ONE, "4111").getCodigoOperacion());
    }

    @Test
    void pagoEfectivoSeUsaIgualQueLasOtrasPasarelas() {
        RegistroPasarelas registro = new RegistroPasarelas(List.of(new YapeAdapter(), new PagoEfectivoAdapter()));
        PasarelaPago pasarela = registro.obtener("PagoEfectivo");
        assertTrue(pasarela.pagar(new BigDecimal("80.50"), "cliente@empresa.pe").getCodigoOperacion().startsWith("CIP "));
        assertFalse(pasarela.pagar(new BigDecimal("80.50"), "sin-correo").isAprobado());
    }

    // Proxy

    private PedidoRepositorio repositorioConUnaVenta(YearMonth mes) {
        PedidoRepositorio repositorio = new PedidoRepositorio();
        Producto laptop = new Producto("CMP-1", "Laptop", "Cómputo", new BigDecimal("2000"), 10, 2);
        Pedido pedido = new Pedido(1, "Cliente", "vendedor", mes.atDay(5).atStartOfDay(),
                List.of(new LineaPedido(laptop, 1, new BigDecimal("2000"))));
        pedido.procesar();
        repositorio.guardar(pedido);
        return repositorio;
    }

    @Test
    void gerenteYContadorVenElReporteCompleto() {
        YearMonth mes = YearMonth.now();
        ServicioReportesProxy proxy = new ServicioReportesProxy(repositorioConUnaVenta(mes));
        ReporteFinanciero reporte = proxy.generar(new Usuario("g", "1", "Gerente", Rol.GERENTE), mes);
        assertTrue(reporte.isCompleto());
        assertEquals(1, reporte.getDetalle().size());
        assertTrue(proxy.generar(new Usuario("c", "1", "Contador", Rol.CONTADOR), mes).isCompleto());
    }

    @Test
    void otrosRolesSoloVenElResumenYSinSesionSeNiega() {
        YearMonth mes = YearMonth.now();
        ServicioReportesProxy proxy = new ServicioReportesProxy(repositorioConUnaVenta(mes));
        ReporteFinanciero resumen = proxy.generar(new Usuario("v", "1", "Vendedor", Rol.VENDEDOR), mes);
        assertFalse(resumen.isCompleto());
        assertTrue(resumen.getDetalle().isEmpty());
        assertEquals(0, new BigDecimal("2000.00").compareTo(resumen.getVentasNetas()));
        assertThrows(AccesoDenegadoException.class, () -> proxy.generar(null, mes));
    }

    @Test
    void elProxyCreaElServicioRealTardeYUsaLaCacheEnMesesCerrados() {
        YearMonth mesPasado = YearMonth.now().minusMonths(1);
        ServicioReportesProxy proxy = new ServicioReportesProxy(repositorioConUnaVenta(mesPasado));
        assertFalse(proxy.servicioRealCreado());
        Usuario gerente = new Usuario("g", "1", "Gerente", Rol.GERENTE);
        proxy.generar(gerente, mesPasado);
        proxy.generar(gerente, mesPasado);
        proxy.generar(new Usuario("c", "1", "Contador", Rol.CONTADOR), mesPasado);
        assertTrue(proxy.servicioRealCreado());
        assertEquals(1, proxy.getConsultasAlReal());
    }
}
