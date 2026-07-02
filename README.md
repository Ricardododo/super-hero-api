# Super Hero API

API REST para buscar personajes de cómics, gestionar favoritos e historial de búsquedas, con autenticación JWT y frontend integrado.

Consume la API externa de **Comic Vine** para obtener información de personajes.

## Tecnologías

- **Backend:** Java 17, Spring Boot 3.3.5, Maven, Tomcat
- **Base de datos:** MySQL con Spring Data JPA / Hibernate
- **Seguridad:** JWT (HS256) con Spring Security
- **Frontend:** HTML, CSS, JavaScript vanilla
- **Documentación:** Swagger/OpenAPI (springdoc)

## Requisitos previos

- Java 17+
- Maven 3.8+
- MySQL 8+
- Postman, cURL o cualquier cliente HTTP (opcional, el frontend basta para probar)

## Configuración y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/Ricardododo/super-hero-api.git
cd super-hero-api
```

### 2. Crear la base de datos en MySQL

```sql
CREATE DATABASE db_superheromarvel_dev;
CREATE USER 'springuser'@'localhost' IDENTIFIED BY 'miclave123';
GRANT ALL PRIVILEGES ON db_superheromarvel_dev.* TO 'springuser'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Configurar `application.properties`

El archivo está en `src/main/resources/application.properties`. Verifica o ajusta:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/db_superheromarvel_dev?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=springuser
spring.datasource.password=miclave123

jwt.secret=miClaveSecretaSuperSeguraParaJWT12345678901234567890
jwt.expiration=86400000

comicvine.api.key=TU_API_KEY_DE_COMIC_VINE
```

> **Nota:** La clave de Comic Vine puede obtenerse registrándote en https://comicvine.gamespot.com/api/. El proyecto incluye una clave por defecto.

### 4. Ejecutar

```bash
mvn spring-boot:run
```

El servidor arrancará en `http://localhost:8080`.

Las tablas (`users`, `favorites`, `search_history`, `custom_comics`) se crean automáticamente gracias a `spring.jpa.hibernate.ddl-auto=update`.

---

## Endpoints de la API

### Autenticación

#### Registro

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "password": "miPassword123",
    "fullName": "Usuario Ejemplo"
  }'
```

#### Inicio de sesión

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario@example.com",
    "password": "miPassword123"
  }'
```

Respuesta:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "usuario@example.com",
  "fullName": "Usuario Ejemplo",
  "role": "USER"
}
```

### Búsqueda de personajes (requiere JWT)

```bash
curl "http://localhost:8080/api/characters?name=Batman&limit=10&offset=0" \
  -H "Authorization: Bearer <token>"
```

| Parámetro | Tipo | Descripción |
|-----------|------|-------------|
| `name` | string | Término de búsqueda (obligatorio) |
| `limit` | integer | Resultados por página (opcional, default 20) |
| `offset` | integer | Paginación (opcional, default 0) |

#### Detalle de personaje por ID

```bash
curl "http://localhost:8080/api/characters/{id}" \
  -H "Authorization: Bearer <token>"
```

### Favoritos (requiere JWT)

#### Listar favoritos del usuario

```bash
curl http://localhost:8080/api/favorites \
  -H "Authorization: Bearer <token>"
```

#### Añadir / Eliminar favorito (toggle)

```bash
curl -X POST "http://localhost:8080/api/favorites/{characterId}?name=Superman" \
  -H "Authorization: Bearer <token>"
```

Si el personaje ya está en favoritos, se elimina. Si no, se añade. Se devuelve `"Favorito añadido"` o `"Favorito eliminado"`.

### Historial de búsquedas (requiere JWT)

```bash
curl http://localhost:8080/api/history \
  -H "Authorization: Bearer <token>"
```

Devuelve un array con los términos buscados y su fecha, ordenados del más reciente al más antiguo.

---

## Uso con Postman

1. Haz una petición **POST** a `http://localhost:8080/api/auth/login` con el body JSON de credenciales.
2. Copia el `token` de la respuesta.
3. En las siguientes peticiones, ve a la pestaña **Authorization** → tipo **Bearer Token** y pega el token.
4. Flujo recomendado:
   - **Registrarse** → `POST /api/auth/register`
   - **Iniciar sesión** → `POST /api/auth/login`
   - **Buscar personajes** → `GET /api/characters?name=Spiderman`
   - **Añadir a favoritos** → `POST /api/favorites/{id}?name=Spiderman`
   - **Listar favoritos** → `GET /api/favorites`
   - **Ver historial** → `GET /api/history`

---

## Frontend

El proyecto incluye un frontend en `src/main/resources/static/`:

- `index.html` — Página principal con buscador, grid de resultados y modal de detalle.
- `script.js` — Lógica del cliente: autenticación, búsqueda, favoritos e historial.

Para usarlo, abre `http://localhost:8080` después de arrancar el backend. Regístrate, inicia sesión y empieza a buscar personajes.

---

## Documentación Swagger

La API dispone de documentación interactiva en:

- UI: `http://localhost:8080/swagger-ui-custom.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

---

## Posibles mejoras futuras

- Paginación y filtros avanzados en favoritos e historial.
- Rol administrador con panel de gestión.
- Tests unitarios e integrales.
- Cacheo avanzado con Redis.
- DTOs específicos para respuestas de favoritos e historial (evitar exponer entidades JPA).
- Despliegue con Docker y docker-compose.
- Refresh tokens y blacklist de JWT.

---

## Autor

**Ricardo Hernández**

---

## Licencia

Este proyecto está bajo la licencia MIT. Consulta el archivo `LICENSE` para más detalles.
