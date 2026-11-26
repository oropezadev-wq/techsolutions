package pe.idat.techsolutions.pago.externo;

// Simula Yape: trabaja en céntimos y devuelve un número de operación, o -1 si falla
public class YapeApi {

    public long transferir(String celular, long centimos) {
        if (celular == null || !celular.matches("9\\d{8}") || centimos <= 0) {
            return -1;
        }
        return 100000 + Math.abs((celular + centimos).hashCode() % 900000);
    }
}
