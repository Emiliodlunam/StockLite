# StockLite 📦

Mini ERP de inventario con backend Spring Boot y frontend React. Gestión de productos, categorías, movimientos de stock con auditoría completa y alertas de stock bajo.

## Stack

**Backend:** Java 17 · Spring Boot 3.2 · Spring Security 6 · JWT  
**Base de datos:** PostgreSQL · Spring Data JPA · `@Version` (concurrencia optimista)  
**Frontend:** React · Context API · CSS vanilla  
**Infra:** Docker + docker-compose (3 servicios: db + backend + frontend)  
**Testing:** JUnit 5 + Mockito

## Levantar en 1 comando

```bash
docker-compose up --build
```

| Servicio | URL |
|----------|-----|
| Backend API | http://localhost:8083 |
| Swagger UI | http://localhost:8083/swagger-ui.html |
| Frontend React | http://localhost:5173 |

## Endpoints del backend

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login → JWT |
| GET | `/api/productos` | Listar (filtros: nombre, categoriaId) |
| POST | `/api/productos` | Crear producto + stock inicial |
| PUT | `/api/productos/{id}` | Actualizar datos |
| DELETE | `/api/productos/{id}` | Desactivar (soft delete) |
| GET | `/api/productos/alertas/stock-bajo` | Productos en nivel crítico |
| GET | `/api/productos/dashboard` | Métricas generales |
| POST | `/api/movimientos` | Registrar ENTRADA / SALIDA / AJUSTE |
| GET | `/api/movimientos/producto/{id}` | Historial por producto |
| GET | `/api/movimientos` | Todos los movimientos |

## Ejecutar tests

```bash
cd backend && mvn test
```

## Decisiones técnicas

- **`@Version` en Producto**: control de concurrencia optimista — si dos usuarios intentan modificar el stock del mismo producto al mismo tiempo, uno recibe un error de conflicto en lugar de que se pierdan unidades silenciosamente. Clave en sistemas de inventario.
- **Movimiento como audit log**: cada cambio de stock genera un registro con `stockAnterior`, `stockResultante`, tipo, motivo y usuario — trazabilidad completa sin depender de logs externos.
- **`ajustarStock()` en la entidad**: la lógica de validación de stock insuficiente vive en el modelo, no en el servicio — el modelo defiende sus propias invariantes.
- **Soft delete en productos**: desactivar en lugar de borrar preserva el historial de movimientos asociados.
- **Context API para auth**: solución ligera para manejar el JWT en el frontend sin Redux — adecuado para la escala de este proyecto.
