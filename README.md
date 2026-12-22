# E-Comerce

Sistema de tienda online con tres versiones (TOP, MID y LOW) sobre un único código.

- `backend/`: Java 21, Spring Boot 4, PostgreSQL y Redis.
- `web/`: Next.js 16, TypeScript y Tailwind.

## Levantar el backend

Hace falta Java 21 y Docker. Desde la carpeta `backend`:

1. Copiar `.env.example` como `.env` y completar `DB_PASSWORD` y `JWT_SECRETO`. Con
   `ADMIN_EMAIL` y `ADMIN_PASSWORD` se crea la cuenta de administrador al iniciar.
2. Prender la base y Redis: `docker compose up -d`
3. Iniciar: `./mvnw spring-boot:run` (en Windows, `.\mvnw.cmd spring-boot:run`). Queda en http://localhost:8080

Pruebas: `./mvnw test`. No necesitan Docker.

## Levantar la web

Hace falta Node 20.9 o más nuevo. Desde la carpeta `web`:

1. Copiar `.env.example` como `.env.local`.
2. `npm install`
3. `npm run dev`. Queda en http://localhost:3000

El registro y el ingreso necesitan el backend prendido. El resto funciona solo, con productos de
muestra, hasta que el backend tenga el catálogo público.

| Carpeta de `web/src` | Qué va |
|---|---|
| `app` | Las páginas. Cada carpeta es una dirección |
| `componentes` | Partes que se reutilizan entre páginas |
| `configuracion/tienda.ts` | Nombre, contacto y qué incluye cada versión (TOP, MID, LOW) |
| `servicios` | De dónde salen los datos: catálogo (hoy de muestra) y sesión (backend) |
| `datos` | Productos y preguntas de muestra |
| `tipos` | Formatos de las respuestas del backend |

La versión se elige con `NEXT_PUBLIC_VERSION`. Las imágenes de `web/public/muestra` son
ilustraciones propias, hechas para la demo.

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
| `configuracion/imagenes` | Dónde se guardan las imágenes de productos |

En `backend/src/test/java/com/ecomerce/ejemplo/Ejemplo.java` hay una entidad inventada que
recorre todas las capas. Sirve de guía para agregar una real.

## Endpoints

| Ruta | Qué hace | Quién |
|---|---|---|
| `POST /api/auth/registro` | Crea una cuenta de cliente y la deja con la sesión iniciada | Todos |
| `POST /api/auth/login` | Inicia sesión. Con 5 fallos seguidos bloquea ese mail 15 minutos | Todos |
| `POST /api/auth/refresh` | Cambia el refresh token (7 días, un solo uso) por una sesión nueva | Todos |
| `POST /api/imagenes` | Sube una imagen (campo `archivo`, hasta 5 MB) y devuelve su referencia | Admin |
| `GET /api/admin/productos` y `/{id}` | Lista y muestra productos | Admin |
| `POST /api/admin/productos` | Crea un producto | Admin |
| `PUT /api/admin/productos/{id}` | Modifica un producto. Reemplaza todos sus datos | Admin |
| `GET`, `POST`, `PUT` y `DELETE` en `/api/admin/categorias` | Administra las categorías. No deja eliminar una con productos | Admin |
| `POST /api/admin/productos/{id}/eliminacion` | Primera confirmación: devuelve un código que dura 5 minutos | Admin |
| `DELETE /api/admin/productos/{id}?codigo=...` | Segunda confirmación: elimina (borrado lógico) | Admin |

El token va en el encabezado `Authorization: Bearer ...` y dura 24 horas.

Ejemplo de producto:

```json
{
  "nombre": "Remera lisa",
  "descripcion": "Algodón",
  "precio": 15000.50,
  "color": "Negro",
  "sexo": "UNISEX",
  "categoriaId": 1,
  "imagenes": ["referencia-que-devolvió-la-subida.png"],
  "talles": [{ "talle": "M", "stock": 3 }, { "talle": "L", "stock": 0 }],
  "stockMinimo": 2,
  "destacado": true,
  "variantes": [7]
}
```

- `sexo`: `HOMBRE`, `MUJER` o `UNISEX`.
- `categoriaId`: obligatorio. La categoría se crea antes.
- `destacado`: opcional. Los destacados aparecen primero en el inicio de la tienda.
- Sin talles (una gorra, por ejemplo) se manda `stock` en lugar de `talles`.
- Cada color es un producto. `variantes` lleva los ids de los otros colores; al crear alcanza
  con uno solo para entrar al grupo entero.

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
