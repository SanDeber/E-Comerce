# E-Comerce

Sistema de tienda online con tres versiones (TOP, MID y LOW) sobre un único código.

- `backend/`: Java 21, Spring Boot 4, PostgreSQL y Redis.

## Levantar el backend

Hace falta Java 21 y Docker. Desde la carpeta `backend`:

1. Copiar `.env.example` como `.env` y completar `DB_PASSWORD` y `JWT_SECRETO`.
2. Prender la base y Redis: `docker compose up -d`
3. Iniciar: `./mvnw spring-boot:run` (en Windows, `.\mvnw.cmd spring-boot:run`). Queda en http://localhost:8080

Pruebas: `./mvnw test`. No necesitan Docker.

## Carpetas del backend

Dentro de `backend/src/main/java/com/ecomerce`:

| Carpeta | Qué va |
|---|---|
| `controladores` | Endpoints de la API |
| `modelos` | Clases que representan las tablas. Extienden `EntidadBase` |
| `repositorios` | Consultas a la base. Extienden `RepositorioBase` |
| `dtos/request`, `dtos/response` | Datos que entran y datos que salen |
| `mappers` | Request a entidad y entidad a response. Implementan `MapperBase` |
| `servicios/interfaces/dominio` | Interfaces con get, post, put y delete |
| `servicios/interfaces/otros` | Interfaces de los demás servicios (login, imágenes, pagos) |
| `servicios/implementaciones/dominio` | Implementaciones. Extienden `ServicioDominioBase`, que ya resuelve get, post, put y delete |
| `servicios/implementaciones/otros` | Implementaciones de los demás servicios |
| `utilidades` | Código reutilizable |
| `configuracion/respuesta` | `BaseResponse`, el formato de todas las respuestas |
| `configuracion/errores` | Manejo global de errores |
| `configuracion/errores/personalizados` | Un archivo por cada error propio |
| `configuracion/seguridad` | Tokens, rutas públicas y permisos |

En `backend/src/test/java/com/ecomerce/ejemplo/Ejemplo.java` hay una entidad inventada que
recorre todas las capas. Sirve de guía para agregar una real.

## Formato de las respuestas

```json
{
  "exito": false,
  "mensaje": "Hay datos inválidos",
  "datos": null,
  "errores": [{ "campo": "nombre", "mensaje": "El nombre es obligatorio" }],
  "fecha": "2026-12-21T23:00:00Z"
}
```

Para devolver un error desde un servicio alcanza con lanzar uno de los personalizados, por
ejemplo `throw new ConflictoException("Ese mail ya está registrado")`.
