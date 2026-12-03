package pe.idat.techsolutions;

import org.junit.jupiter.api.Test;
import pe.idat.techsolutions.modelo.Rol;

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
}
