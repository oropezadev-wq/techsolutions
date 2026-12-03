package pe.idat.techsolutions.pago.externo;

// Simula PagoEfectivo: recibe el monto como double y un correo, y genera un código CIP
// para pagar en agentes o bancos; devuelve null si los datos no son válidos
public class PagoEfectivoApi {

    public Integer generarCip(double monto, String correo) {
        if (correo == null || !correo.contains("@") || !correo.contains(".") || monto <= 0) {
            return null;
        }
        return 10000000 + Math.abs((correo + monto).hashCode() % 90000000);
    }
}
