package pe.idat.techsolutions;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import pe.idat.techsolutions.controlador.SesionInterceptor;
import pe.idat.techsolutions.modelo.Rol;
import pe.idat.techsolutions.modelo.Usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PerfilesTest {

    @Test
    void elVendedorRegistraPedidosPeroNoConfiguraElSistema() {
        assertTrue(Rol.VENDEDOR.puedeEntrar("ventas"));
        assertFalse(Rol.VENDEDOR.puedeEntrar("pasarelas"));
        assertFalse(Rol.VENDEDOR.puedeEntrar("productos"));
    }

    @Test
    void elAdministradorConfiguraPeroNoVende() {
        assertTrue(Rol.ADMINISTRADOR.puedeEntrar("pasarelas"));
        assertTrue(Rol.ADMINISTRADOR.puedeEntrar("precios"));
        assertFalse(Rol.ADMINISTRADOR.puedeEntrar("ventas"));
    }

    @Test
    void elGerenteConsultaElStockPeroNoLoCambia() {
        assertTrue(Rol.GERENTE.puedeEntrar("productos"));
        assertTrue(Rol.GERENTE.puedeEntrar("pedidos"));
        assertFalse(Rol.GERENTE.puedeEntrar("inventario"));
        assertFalse(Rol.GERENTE.puedeEntrar("ventas"));
    }

    @Test
    void elContadorSoloConsultaPedidosYReportes() {
        assertTrue(Rol.CONTADOR.puedeEntrar("pedidos"));
        assertTrue(Rol.CONTADOR.puedeEntrar("reportes"));
        assertFalse(Rol.CONTADOR.puedeEntrar("ventas"));
        assertFalse(Rol.CONTADOR.puedeEntrar("productos"));
    }

    @Test
    void comprasCambiaElStockPeroNoVende() {
        assertTrue(Rol.COMPRAS.puedeEntrar("productos"));
        assertTrue(Rol.COMPRAS.puedeEntrar("inventario"));
        assertFalse(Rol.COMPRAS.puedeEntrar("ventas"));
        assertFalse(Rol.COMPRAS.puedeEntrar("pedidos"));
    }

    @Test
    void unaRutaAjenaVuelveAlCatalogoConAviso() throws Exception {
        SesionInterceptor interceptor = new SesionInterceptor();

        MockHttpServletRequest gerente = new MockHttpServletRequest("POST", "/productos/ACC-001/minimo");
        gerente.getSession().setAttribute(SesionInterceptor.USUARIO, new Usuario("gerente", "123", "Gerente", Rol.GERENTE));
        MockHttpServletResponse respuesta = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(gerente, respuesta, null));
        assertEquals("/catalogo?sinAcceso", respuesta.getRedirectedUrl());

        MockHttpServletRequest compras = new MockHttpServletRequest("POST", "/productos/ACC-001/minimo");
        compras.getSession().setAttribute(SesionInterceptor.USUARIO, new Usuario("compras", "123", "Compras", Rol.COMPRAS));
        assertTrue(interceptor.preHandle(compras, new MockHttpServletResponse(), null));
    }
}
