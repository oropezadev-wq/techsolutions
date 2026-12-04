package pe.idat.techsolutions;

import org.junit.jupiter.api.Test;
import pe.idat.techsolutions.catalogo.Catalogo;
import pe.idat.techsolutions.catalogo.FiltroCatalogo;
import pe.idat.techsolutions.catalogo.PaginaCatalogo;
import pe.idat.techsolutions.inventario.AlertaCompras;
import pe.idat.techsolutions.inventario.AlertaGerente;
import pe.idat.techsolutions.inventario.BandejaNotificaciones;
import pe.idat.techsolutions.modelo.LineaPedido;
import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.modelo.Producto;
import pe.idat.techsolutions.modelo.Rol;
import pe.idat.techsolutions.pedido.AplicarDescuentoComando;
import pe.idat.techsolutions.pedido.CancelarPedidoComando;
import pe.idat.techsolutions.pedido.CrearPedidoComando;
import pe.idat.techsolutions.pedido.HistorialComandos;
import pe.idat.techsolutions.pedido.ProcesarPedidoComando;
import pe.idat.techsolutions.precio.CalculadoraPrecio;
import pe.idat.techsolutions.precio.PrecioConDescuento;
import pe.idat.techsolutions.precio.PrecioDinamico;
import pe.idat.techsolutions.precio.PrecioEstandar;
import pe.idat.techsolutions.repositorio.PedidoRepositorio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatronesComportamientoTest {

    private Producto producto(String codigo, String categoria, String precio, int stock, int minimo) {
        return new Producto(codigo, "Producto " + codigo, categoria, new BigDecimal(precio), stock, minimo);
    }

    private Pedido pedido(Producto producto, int cantidad) {
        return new Pedido(1, "Cliente", "vendedor", LocalDateTime.now(),
                List.of(new LineaPedido(producto, cantidad, producto.getPrecioBase())));
    }

    // Observer

    @Test
    void alBajarDelMinimoSeAvisaAGerenteYCompras() {
        BandejaNotificaciones bandeja = new BandejaNotificaciones();
        Producto mouse = producto("ACC-1", "Accesorios", "50", 10, 5);
        mouse.agregarObservador(new AlertaGerente(bandeja));
        mouse.agregarObservador(new AlertaCompras(bandeja));

        mouse.descontarStock(4);
        assertTrue(bandeja.deRol(Rol.GERENTE).isEmpty());

        mouse.descontarStock(2);
        assertEquals(1, bandeja.deRol(Rol.GERENTE).size());
        assertEquals(1, bandeja.deRol(Rol.COMPRAS).size());
        assertTrue(bandeja.deRol(Rol.VENDEDOR).isEmpty());
    }

    @Test
    void elStockMinimoSeConfiguraPorProducto() {
        BandejaNotificaciones bandeja = new BandejaNotificaciones();
        Producto router = producto("RED-1", "Redes", "200", 8, 2);
        router.agregarObservador(new AlertaCompras(bandeja));
        router.setStockMinimo(10);
        assertTrue(router.isStockBajo());
        assertEquals(1, bandeja.deRol(Rol.COMPRAS).size());
        assertThrows(IllegalArgumentException.class, () -> router.setStockMinimo(-1));
    }

    // Command y Memento

    @Test
    void deshacerUnDescuentoDevuelveElTotalAnterior() {
        Pedido pedido = pedido(producto("CMP-1", "Cómputo", "1000", 5, 1), 2);
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new AplicarDescuentoComando(pedido, "vendedor", new BigDecimal("10")));
        assertEquals(0, new BigDecimal("1800.00").compareTo(pedido.getTotal()));

        historial.deshacerUltimo(1);
        assertEquals(0, new BigDecimal("2000.00").compareTo(pedido.getTotal()));
    }

    @Test
    void deshacerElProcesoVuelveAlEstadoCreadoYDevuelveElStock() {
        Producto laptop = producto("CMP-1", "Cómputo", "1000", 5, 1);
        Pedido pedido = pedido(laptop, 3);
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new ProcesarPedidoComando(pedido, "vendedor"));
        assertEquals(2, laptop.getStock());
        assertEquals("Procesado", pedido.getEstado().getNombre());

        historial.deshacerUltimo(1);
        assertEquals(5, laptop.getStock());
        assertEquals("Creado", pedido.getEstado().getNombre());
    }

    @Test
    void elHistorialRegistraLasAccionesEnOrdenYDeshaceLaUltima() {
        Pedido pedido = pedido(producto("CMP-1", "Cómputo", "1000", 5, 1), 1);
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new AplicarDescuentoComando(pedido, "vendedor", new BigDecimal("5")));
        historial.ejecutar(new CancelarPedidoComando(pedido, "vendedor"));
        assertEquals(2, historial.dePedido(1).size());

        assertEquals("Cancelar pedido", historial.deshacerUltimo(1).getDescripcion());
        assertEquals("Creado", pedido.getEstado().getNombre());
        assertEquals(0, new BigDecimal("5").compareTo(pedido.getDescuento()));
    }

    // State

    @Test
    void elPedidoCambiaLoQuePermiteSegunSuEstado() {
        Pedido pedido = pedido(producto("CMP-1", "Cómputo", "1000", 5, 1), 1);
        assertThrows(IllegalStateException.class, () -> pedido.registrarPago("Yape"));

        pedido.procesar();
        assertThrows(IllegalStateException.class, () -> pedido.aplicarDescuento(BigDecimal.TEN));
        assertThrows(IllegalStateException.class, pedido::procesar);

        pedido.cancelar();
        assertThrows(IllegalStateException.class, pedido::procesar);
        assertThrows(IllegalStateException.class, pedido::cancelar);
    }

    @Test
    void cadaEstadoDiceQueAccionesMuestraLaPantalla() {
        Producto teclado = producto("T1", "Accesorios", "100", 10, 2);
        Pedido pedido = pedido(teclado, 1);
        assertTrue(pedido.getEstado().permiteProcesar());
        assertFalse(pedido.getEstado().permiteCobrar());
        pedido.procesar();
        assertFalse(pedido.getEstado().permiteDescuento());
        assertTrue(pedido.getEstado().permiteCobrar());
        pedido.registrarPago("Yape - op. 1");
        assertEquals("Pagado", pedido.getEstado().getNombre());
        assertFalse(pedido.getEstado().permiteCobrar());
        assertFalse(pedido.getEstado().permiteCancelar());
        assertFalse(pedido.getEstado().permiteDeshacer());
    }

    @Test
    void unPedidoCobradoNoSeCancelaNiSeRevierte() {
        Producto mouse = producto("ACC-1", "Accesorios", "50", 10, 2);
        Pedido pedido = pedido(mouse, 2);
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new ProcesarPedidoComando(pedido, "vendedor"));
        pedido.registrarPago("Yape - op. 1");

        assertThrows(IllegalStateException.class, pedido::cancelar);
        assertFalse(pedido.getEstado().permiteDeshacer());
        assertEquals(8, mouse.getStock());
        assertTrue(pedido.isPagado());
    }

    @Test
    void cancelarUnPedidoProcesadoDevuelveElStock() {
        Producto disco = producto("ACC-1", "Accesorios", "300", 4, 1);
        Pedido pedido = pedido(disco, 3);
        pedido.procesar();
        assertEquals(1, disco.getStock());
        pedido.cancelar();
        assertEquals(4, disco.getStock());
    }

    // Strategy

    @Test
    void elMismoProductoTieneOtroPrecioSegunLaEstrategia() {
        Producto mouse = producto("ACC-1", "Accesorios", "100.00", 50, 5);
        CalculadoraPrecio calculadora = new CalculadoraPrecio();
        assertEquals(new BigDecimal("100.00"), calculadora.precioDe(mouse, 1));

        calculadora.setEstrategia(new PrecioConDescuento(new BigDecimal("20")));
        assertEquals(new BigDecimal("80.00"), calculadora.precioDe(mouse, 1));

        calculadora.setEstrategia(new PrecioDinamico(true));
        assertEquals(new BigDecimal("115.00"), calculadora.precioDe(mouse, 1));
        assertEquals(new BigDecimal("110.00"), calculadora.precioDe(mouse, 10));

        calculadora.setEstrategia(new PrecioEstandar());
        assertEquals(new BigDecimal("100.00"), calculadora.precioDe(mouse, 1));
    }

    // Iterator

    @Test
    void elIteradorRecorreSoloLosProductosDelFiltro() {
        Catalogo catalogo = new Catalogo(List.of(
                producto("RED-1", "Redes", "10", 1, 0),
                producto("CMP-1", "Cómputo", "10", 1, 0),
                producto("RED-2", "Redes", "10", 1, 0)));
        Iterator<Producto> it = catalogo.iterador(new FiltroCatalogo("", "Redes"));
        int cantidad = 0;
        while (it.hasNext()) {
            assertEquals("Redes", it.next().getCategoria());
            cantidad++;
        }
        assertEquals(2, cantidad);
        assertFalse(it.hasNext());
    }

    @Test
    void lasPaginasRespetanElTamanoYElTotal() {
        Catalogo catalogo = new Catalogo(List.of(
                producto("A-1", "Cómputo", "10", 1, 0), producto("A-2", "Cómputo", "10", 1, 0),
                producto("A-3", "Cómputo", "10", 1, 0), producto("A-4", "Cómputo", "10", 1, 0),
                producto("A-5", "Cómputo", "10", 1, 0)));
        PaginaCatalogo primera = catalogo.pagina(1, 2, FiltroCatalogo.ninguno());
        PaginaCatalogo ultima = catalogo.pagina(3, 2, FiltroCatalogo.ninguno());
        assertEquals(2, primera.getProductos().size());
        assertEquals(3, primera.getTotalPaginas());
        assertEquals(1, ultima.getProductos().size());
        assertFalse(ultima.haySiguiente());
        assertEquals(3, catalogo.pagina(9, 2, FiltroCatalogo.ninguno()).getNumero());
    }

    // Casos de error

    @Test
    void unObservadorQuitadoYaNoRecibeAlertas() {
        BandejaNotificaciones bandeja = new BandejaNotificaciones();
        AlertaCompras compras = new AlertaCompras(bandeja);
        Producto teclado = producto("ACC-2", "Accesorios", "80", 6, 5);
        teclado.agregarObservador(compras);
        teclado.quitarObservador(compras);
        teclado.descontarStock(3);
        assertTrue(bandeja.deRol(Rol.COMPRAS).isEmpty());
    }

    @Test
    void registrarUnPedidoNoSeDeshaceYElPedidoNoSeBorra() {
        PedidoRepositorio repositorio = new PedidoRepositorio();
        Pedido pedido = pedido(producto("CMP-1", "Cómputo", "1000", 5, 1), 1);
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new CrearPedidoComando(pedido, "vendedor", repositorio));

        assertFalse(historial.hayAccionParaDeshacer(1));
        assertThrows(IllegalStateException.class, () -> historial.deshacerUltimo(1));
        assertTrue(repositorio.buscar(1).isPresent());
    }

    @Test
    void elPedidoSoloAceptaDescuentosDeLaLista() {
        Pedido pedido = pedido(producto("CMP-1", "Cómputo", "1000", 5, 1), 1);
        assertThrows(IllegalArgumentException.class, () -> pedido.aplicarDescuento(new BigDecimal("40")));
        assertThrows(IllegalArgumentException.class, () -> pedido.aplicarDescuento(new BigDecimal("12")));
        pedido.aplicarDescuento(new BigDecimal("30"));
        assertEquals(0, new BigDecimal("700.00").compareTo(pedido.getTotal()));
    }

    @Test
    void siFaltaStockAlDeshacerLaCancelacionElPedidoQuedaComoEstaba() {
        Producto disco = producto("ACC-1", "Accesorios", "300", 3, 1);
        Pedido pedido = pedido(disco, 3);
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new ProcesarPedidoComando(pedido, "vendedor"));
        historial.ejecutar(new CancelarPedidoComando(pedido, "vendedor"));
        disco.descontarStock(1);

        assertThrows(IllegalArgumentException.class, () -> historial.deshacerUltimo(1));
        assertEquals("Cancelado", pedido.getEstado().getNombre());
        assertEquals(2, disco.getStock());
    }

    @Test
    void noSePuedeDeshacerSiElPedidoNoTieneAcciones() {
        HistorialComandos historial = new HistorialComandos();
        assertThrows(IllegalStateException.class, () -> historial.deshacerUltimo(1));
    }

    @Test
    void unDescuentoFueraDeRangoSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> new PrecioConDescuento(new BigDecimal("-5")));
        assertThrows(IllegalArgumentException.class, () -> new PrecioConDescuento(new BigDecimal("95")));
    }

    @Test
    void elIteradorAvisaCuandoYaNoHayProductos() {
        Catalogo catalogo = new Catalogo(List.of(producto("RED-1", "Redes", "10", 1, 0)));
        Iterator<Producto> it = catalogo.iterador(FiltroCatalogo.ninguno());
        it.next();
        assertThrows(java.util.NoSuchElementException.class, it::next);
    }
}
