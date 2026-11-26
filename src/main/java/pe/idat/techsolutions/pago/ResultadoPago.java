package pe.idat.techsolutions.pago;

public class ResultadoPago {
    private final boolean aprobado;
    private final String codigoOperacion;
    private final String mensaje;

    private ResultadoPago(boolean aprobado, String codigoOperacion, String mensaje) {
        this.aprobado = aprobado;
        this.codigoOperacion = codigoOperacion;
        this.mensaje = mensaje;
    }

    public static ResultadoPago aprobado(String codigoOperacion) {
        return new ResultadoPago(true, codigoOperacion, "Pago aprobado");
    }

    public static ResultadoPago rechazado(String mensaje) {
        return new ResultadoPago(false, null, mensaje);
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public String getCodigoOperacion() {
        return codigoOperacion;
    }

    public String getMensaje() {
        return mensaje;
    }
}
