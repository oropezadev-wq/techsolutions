# TechSolutions: ventas, inventario y reportes

Aplicación web para pymes que gestiona pedidos, pagos, stock y reportes financieros. Es el proyecto de la evaluación final de Patrones de Diseño de Software (IDAT). **Estado: avance preliminar.**

## Patrones aplicados

| Requisito | Patrón | Paquete |
|---|---|---|
| RF1, RF2: pagos con PayPal, Yape y Plin | Adapter | `pago` |
| RF3, RF4: reportes según el rol | Proxy (con carga perezosa y caché) | `reporte` |
| RF5, RF6: alertas de stock bajo | Observer | `inventario` |
| RF7, RF8: acciones del pedido y deshacer | Command y Memento | `pedido` |
| Reglas según el estado del pedido | State | `pedido.estado` |
| RF9, RF10: políticas de precios | Strategy | `precio` |
| RF11, RF12: catálogo con páginas y filtros | Iterator | `catalogo` |

Los diagramas están en `docs/uml`.

## Requisitos

- Java 21
- No hace falta instalar Maven: el proyecto trae `mvnw`.

## Cómo ejecutarlo

```bash
git clone https://github.com/oropezadev-wq/techsolutions.git
cd techsolutions
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

Abrir http://localhost:8080. Usuarios de prueba (contraseña `123`): `admin`, `gerente`, `contador`, `compras` y `vendedor`. Los datos se guardan en memoria y se reinician al apagar la aplicación.

## Pruebas

```bash
./mvnw test
```

18 pruebas unitarias: una o más por cada patrón y una que comprueba que la aplicación arranca.

## Pendiente para la entrega final

- Prototipo interactivo en Figma
- Pruebas de usabilidad y mejoras
- Documentación completa de la sustentación

## Licencia

MIT. Ver `LICENSE`.
