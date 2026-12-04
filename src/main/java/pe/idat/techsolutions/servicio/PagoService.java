package pe.idat.techsolutions.servicio;

import org.springframework.stereotype.Service;
import pe.idat.techsolutions.modelo.Pedido;
import pe.idat.techsolutions.pago.PasarelaPago;
import pe.idat.techsolutions.pago.RegistroPasarelas;
import pe.idat.techsolutions.pago.ResultadoPago;

// GRASP Bajo acoplamiento: cobra con cualquier PasarelaPago sin saber cuál es
@Service
public class PagoService {
    private final RegistroPasarelas pasarelas;
    private final PedidoService pedidos;

    public PagoService(RegistroPasarelas pasarelas, PedidoService pedidos) {
        this.pasarelas = pasarelas;
        this.pedidos = pedidos;
    }

    public ResultadoPago cobrar(int numeroPedido, String nombrePasarela, String cuenta) {
        Pedido pedido = pedidos.buscar(numeroPedido);
        if (!pedido.getEstado().permiteCobrar()) {
            throw new IllegalStateException("Solo se cobra un pedido procesado y pendiente de pago");
        }
        PasarelaPago pasarela = pasarelas.obtener(nombrePasarela);
        ResultadoPago resultado = pasarela.pagar(pedido.getTotal(), cuenta == null ? "" : cuenta.trim());
        if (resultado.isAprobado()) {
            pedido.registrarPago(pasarela.getNombre() + " - op. " + resultado.getCodigoOperacion());
        }
        return resultado;
    }
}
