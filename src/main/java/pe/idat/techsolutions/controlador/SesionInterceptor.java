package pe.idat.techsolutions.controlador;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import pe.idat.techsolutions.modelo.Usuario;

import java.util.LinkedHashMap;
import java.util.Map;

// Si no hay sesión, manda al inicio de sesión; si el perfil no tiene la opción, vuelve al catálogo
@Component
public class SesionInterceptor implements HandlerInterceptor {
    public static final String USUARIO = "usuario";

    // Ruta y opción del menú a la que pertenece (la más específica primero)
    private static final Map<String, String> SECCIONES = new LinkedHashMap<>();

    static {
        SECCIONES.put("/pedidos/nuevo", "ventas");
        SECCIONES.put("/pedidos", "pedidos");
        SECCIONES.put("/productos", "productos");
        SECCIONES.put("/reportes", "reportes");
        SECCIONES.put("/configuracion/pasarelas", "pasarelas");
        SECCIONES.put("/configuracion/precios", "precios");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Usuario usuario = (Usuario) request.getSession().getAttribute(USUARIO);
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        String seccion = seccionDe(request);
        if (seccion != null && !usuario.getRol().puedeEntrar(seccion)) {
            response.sendRedirect(request.getContextPath() + "/catalogo?sinAcceso");
            return false;
        }
        return true;
    }

    private String seccionDe(HttpServletRequest request) {
        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        // Registrar un pedido o cambiarlo (procesar, descuento, cobrar...) es trabajo de ventas; verlo, no
        if (ruta.startsWith("/pedidos") && "POST".equals(request.getMethod())) {
            return "ventas";
        }
        // Ver el stock es de Gerente y Compras; cambiar el mínimo o reponer, solo de Compras
        if (ruta.startsWith("/productos") && "POST".equals(request.getMethod())) {
            return "inventario";
        }
        for (Map.Entry<String, String> entrada : SECCIONES.entrySet()) {
            if (ruta.startsWith(entrada.getKey())) {
                return entrada.getValue();
            }
        }
        return null;
    }
}
