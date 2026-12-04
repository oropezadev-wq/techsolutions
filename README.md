# TechSolutions: ventas, inventario y reportes

Aplicación web para pymes que gestiona pedidos, pagos, stock y reportes financieros. Es el proyecto de la evaluación final de Patrones de Diseño de Software (IDAT).

## Patrones aplicados

| Requisito | Patrón | Paquete |
|---|---|---|
| RF1, RF2: pagos con PayPal, Yape, Plin y PagoEfectivo | Adapter | `pago` |
| RF3, RF4: reportes según el rol | Proxy (con carga perezosa y caché) | `reporte` |
| RF5, RF6: alertas de stock bajo | Observer | `inventario` |
| RF7, RF8: acciones del pedido y deshacer | Command y Memento | `pedido` |
| Reglas según el estado del pedido (Creado, Procesado, Pagado, Cancelado) | State | `pedido.estado` |
| RF9, RF10: políticas de precios | Strategy | `precio` |
| RF11, RF12: catálogo con páginas y filtros | Iterator | `catalogo` |

Los diagramas están en `docs/uml`.

## Patrones GRASP

| Patrón | Dónde se ve |
|---|---|
| Controlador | Cada pantalla tiene su controlador (`PedidoController`, `PasarelaController`, `PrecioController`, `CatalogoController`, `ReporteController`), que recibe el evento y lo delega en un servicio o en la clase del patrón; `PedidoService` coordina el caso de uso de pedidos |
| Creador | `Pedido` crea su `PedidoMemento`, `Catalogo` crea su iterador, `BandejaNotificaciones` crea cada `Notificacion` y `PedidoService` crea las `LineaPedido` con el precio de la estrategia vigente |
| Experto en información | `Pedido` calcula su subtotal y su total porque conoce sus líneas |
| Alta cohesión | Cada clase hace una sola cosa: pasarelas y precios tienen su propio controlador, servicio y pantalla |
| Bajo acoplamiento | Lo que puede variar se usa por su interfaz: `PasarelaPago`, `ObservadorStock`, `ComandoPedido`, `EstrategiaPrecio` y `ServicioReportes`; Spring inyecta los adaptadores, los observadores y el proxy |
| Polimorfismo | Cada estado del pedido, cada estrategia y cada pasarela responde a su manera, sin cadenas de `if` por tipo |

## Perfiles

Cada perfil ve en el menú solo lo que le corresponde; si intenta abrir otra opción por la dirección, vuelve al catálogo.

| Perfil | Qué hace |
|---|---|
| Vendedor | Registra pedidos, aplica descuentos, procesa, cobra y deshace |
| Compras | Revisa el stock, cambia el stock mínimo y repone productos |
| Gerente | Consulta pedidos, el stock (sin cambiarlo) y el reporte financiero completo |
| Contador | Consulta pedidos y el reporte financiero completo |
| Administrador | Habilita pasarelas de pago y elige la estrategia de precios |

Todos ven el catálogo, sus avisos y el reporte; quien no es gerente ni contador solo ve el resumen.

## Requisitos e instalación

- Java 21 (JDK). Por ejemplo, Eclipse Temurin 21 desde adoptium.net. Para comprobarlo: `java -version` debe mostrar 21.
- Git, para clonar el repositorio.
- No hace falta instalar Maven: el proyecto trae `mvnw`, que lo descarga la primera vez.

## Cómo ejecutarlo

```bash
git clone https://github.com/oropezadev-wq/techsolutions.git
cd techsolutions
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

Abrir http://localhost:8080. Para ver varios perfiles a la vez, usar ventanas de navegador distintas (por ejemplo una normal y otra privada), porque cada ventana guarda su propia sesión. Usuarios de prueba (contraseña `123`): `admin`, `gerente`, `contador`, `compras` y `vendedor`. Los datos se guardan en memoria y se reinician al apagar la aplicación.

Si el puerto 8080 está ocupado: `mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` y abrir http://localhost:8081.

## Uso

1. Entrar como `vendedor`: Catálogo (filtro por categoría y páginas), Nuevo pedido, y en el detalle aplicar un descuento de la lista, deshacerlo, procesar y cobrar con una pasarela.
2. Entrar como `compras`: Stock (cambiar el stock mínimo o reponer) y Avisos de stock bajo.
3. Entrar como `gerente` o `contador`: Reportes con el detalle completo; los demás perfiles ven solo el resumen.
4. Entrar como `admin`: Pasarelas de pago (habilitar o deshabilitar) y Estrategia de precios.

Registrar un pedido no se deshace: si fue un error, se cancela y queda en el historial. Un pedido cobrado queda como Pagado y ya no se cancela ni se revierte.

## Pruebas

```bash
./mvnw test
```

34 pruebas unitarias: varias por cada patrón (incluidos casos de error), seis de los permisos de los cinco perfiles y una que comprueba que la aplicación arranca.

## Estructura

```
src/main/java/.../techsolutions
  catalogo/      Iterator
  pago/          Adapter (pago/externo simula las API de cada pasarela)
  reporte/       Proxy
  inventario/    Observer
  pedido/        Command, Memento y State (pedido/estado)
  precio/        Strategy
  controlador/   Controladores web (GRASP Controlador) y permisos por perfil
  servicio/      Casos de uso
  modelo/        Producto, Pedido, Usuario y Rol
src/test/java/   Pruebas unitarias
docs/uml/        Diagramas de clases (PlantUML y PNG)
```

## Licencia

MIT. Ver `LICENSE`.
