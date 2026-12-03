# TechSolutions: ventas, inventario y reportes

Aplicación web para pymes que gestiona pedidos, pagos, stock y reportes financieros. Es el proyecto de la evaluación final de Patrones de Diseño de Software (IDAT).

## Patrones aplicados

| Requisito | Patrón | Paquete |
|---|---|---|
| RF1, RF2: pagos con PayPal, Yape, Plin y PagoEfectivo | Adapter | `pago` |
| RF3, RF4: reportes según el rol | Proxy (con carga perezosa y caché) | `reporte` |
| RF5, RF6: alertas de stock bajo | Observer | `inventario` |
| RF7, RF8: acciones del pedido y deshacer | Command y Memento | `pedido` |
| Reglas según el estado del pedido | State | `pedido.estado` |
| RF9, RF10: políticas de precios | Strategy | `precio` |
| RF11, RF12: catálogo con páginas y filtros | Iterator | `catalogo` |

Los diagramas están en `docs/uml`.

## Patrones GRASP

| Patrón | Dónde se ve |
|---|---|
| Controlador | `PedidoController`, `PasarelaController` y `PrecioController` reciben los eventos de cada pantalla y delegan en un servicio; `PedidoService` coordina el caso de uso de pedidos |
| Creador | `Pedido` crea su `PedidoMemento`, `PedidoService` crea las `LineaPedido` y `BandejaNotificaciones` crea cada `Notificacion` |
| Experto en información | `Pedido` calcula su subtotal y su total porque conoce sus líneas |
| Alta cohesión | Cada clase hace una sola cosa: pasarelas y precios tienen su propio controlador, servicio y pantalla |
| Bajo acoplamiento | Los servicios dependen de interfaces (`PasarelaPago`, `EstrategiaPrecio`, `ObservadorStock`) y Spring inyecta la implementación |
| Polimorfismo | Cada estado del pedido, cada estrategia y cada pasarela responde a su manera, sin cadenas de `if` por tipo |

## Perfiles

Cada perfil ve en el menú solo lo que le corresponde; si intenta abrir otra opción por la dirección, vuelve al catálogo.

| Perfil | Qué hace |
|---|---|
| Vendedor | Registra pedidos, aplica descuentos, procesa, cobra y deshace |
| Compras | Revisa el stock, cambia el stock mínimo y repone productos |
| Gerente | Consulta pedidos, stock y el reporte financiero completo |
| Contador | Consulta pedidos y el reporte financiero completo |
| Administrador | Habilita pasarelas de pago y elige la estrategia de precios |

Todos ven el catálogo, sus avisos y el reporte; quien no es gerente ni contador solo ve el resumen.

## Requisitos

- Java 21
- No hace falta instalar Maven: el proyecto trae `mvnw`.

## Cómo ejecutarlo

```bash
git clone https://github.com/oropezadev-wq/techsolutions.git
cd techsolutions
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

Abrir http://localhost:8080. Para ver varios perfiles a la vez, usar ventanas de navegador distintas (por ejemplo una normal y otra privada), porque cada ventana guarda su propia sesión. Usuarios de prueba (contraseña `123`): `admin`, `gerente`, `contador`, `compras` y `vendedor`. Los datos se guardan en memoria y se reinician al apagar la aplicación.

## Pruebas

```bash
./mvnw test
```

26 pruebas unitarias: varias por cada patrón (incluidos casos de error), dos de los permisos por perfil y una que comprueba que la aplicación arranca.

## Estructura

```
src/main/java/.../techsolutions
  catalogo/      Iterator
  pago/          Adapter (pago/externo simula las API de cada pasarela)
  reporte/       Proxy
  inventario/    Observer
  pedido/        Command, Memento y State (pedido/estado)
  precio/        Strategy
  controlador/   Controladores web (GRASP Controlador)
  servicio/      Casos de uso
  modelo/        Producto, Pedido, Usuario y Rol
src/test/java/   Pruebas unitarias
docs/uml/        Diagramas de clases (PlantUML y PNG)
```

## Licencia

MIT. Ver `LICENSE`.
