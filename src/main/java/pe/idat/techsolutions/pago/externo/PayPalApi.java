package pe.idat.techsolutions.pago.externo;

// Simula la librería de PayPal: cobra en dólares a un correo y devuelve un id o null
public class PayPalApi {

    public String sendPayment(double amountUsd, String email) {
        if (email == null || !email.matches("[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}") || amountUsd <= 0) {
            return null;
        }
        return "PAYID-" + Math.abs((email + amountUsd).hashCode());
    }
}
