# NutriVida – Backend (Spring Boot + MySQL)

Base del backend de NutriVida: 3 entidades independientes (**Producto**, **Cliente**, **Venta**), un repositorio, un servicio y un controlador REST por entidad, con los 5 endpoints CRUD estándar. Los campos coinciden con los del front de React, así que se puede conectar directamente.

## Requisitos
- Java 21 (la versión que trae el `pom.xml`)
- Maven no es obligatorio: el proyecto incluye Maven Wrapper (`mvnw`)
- MySQL en tu equipo (puerto 3306)

## Puesta en marcha
1. **Crear la base de datos.** Ejecuta `database/crear_base_de_datos.sql` en MySQL Workbench o por consola:
   `mysql -u root -p < database/crear_base_de_datos.sql`
   (si no lo haces, Spring la crea sola gracias a `createDatabaseIfNotExist=true`).
   Las tablas ya no las crea Hibernate: las crea Flyway (ver *Migraciones*).
2. **Credenciales.** Edita `src/main/resources/application.properties` y pon tu usuario y contraseña de MySQL en `spring.datasource.username` y `spring.datasource.password`.
3. **Ejecutar.** En la carpeta del proyecto: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`), o ejecuta `NutrividaBackendApplication` desde el IDE. Queda en `http://localhost:8080`.

Al iniciar, **Flyway** aplica las migraciones (crea las tablas `productos`, `clientes` y `ventas` y carga los 4 servicios del catálogo) y se crea el **administrador inicial** (`admin@nutrivida.cl` / `admin1234`, configurable con las variables `ADMIN_CORREO` y `ADMIN_PASSWORD`).

Documentación interactiva (Swagger): `http://localhost:8080/swagger-ui.html`. Con el botón **Authorize** se pega el token que entrega el login.

## Estructura
```
src/main/java/cl/nutrivida/nutrivida_backend/
├── model/        Producto, Cliente, Venta        (entidades JPA, sin relaciones entre ellas)
├── dto/          *Request, ClienteResponse, Login*  (datos de entrada con validaciones y de salida sin contraseña)
├── repository/   ProductoRepository, ...         (JpaRepository + consultas de existencia / búsqueda)
├── service/      Producto, Cliente, Venta, Auth  (reglas de negocio)
├── controller/   Producto, Cliente, Venta, Auth  (@RestController documentados con Swagger)
├── security/     TokenService, FiltroJwt, SecurityConfig   (JWT, BCrypt y permisos por ruta)
├── exception/    excepciones propias + GlobalExceptionHandler (respuestas de error uniformes)
└── config/       CorsConfig, OpenApiConfig, DatosIniciales
```

## Migraciones (Flyway)
Los scripts están en `src/main/resources/db/migration` y se ejecutan en orden al iniciar. Flyway anota cuáles ya corrieron en la tabla `flyway_schema_history`.
- `V1__crear_tablas.sql`: tablas `productos`, `clientes` y `ventas`.
- `V2__catalogo_inicial.sql`: los 4 servicios del catálogo.
- `V3__rol_user.sql`: el rol de los pacientes pasa de `CLIENTE` a `USER`.
- `V4__imagen_url.sql`: la columna `imagen` de `productos` pasa a 500 caracteres para guardar URLs.

Para cambiar la base (una columna nueva, por ejemplo) **no se edita un script ya aplicado**: se crea uno nuevo, como `V5__agregar_columna_x.sql`. Hibernate está en `ddl-auto=validate`, así que si una entidad no coincide con las tablas la app no arranca y avisa qué falta.

Si ya tenías una base creada con la versión anterior, lo más simple (es una base de práctica) es borrarla y dejar que Flyway la cree: `DROP DATABASE nutrivida;`.

## Seguridad
- **Login:** `POST /api/auth/login` con `{ "correo": "...", "password": "..." }` devuelve un token JWT y los datos del usuario. El token se envía en cada petición como `Authorization: Bearer <token>`.
- **Contraseñas:** se guardan cifradas con BCrypt y nunca se devuelven. Si la base viene de la versión anterior (claves en texto plano), cada clave se cifra sola en el primer inicio de sesión.
- **Roles:** `USER` (se asigna siempre al registrarse) y `ADMIN` (solo el administrador inicial; no se puede obtener por la API).

| Recurso | Quién puede |
| :--- | :--- |
| `POST /api/auth/login`, `POST /api/clientes` (registro), `GET /api/productos` y `/{id}` | Público |
| `GET /api/auth/me`, `POST /api/ventas`, `GET /api/ventas/mias` | Usuario con sesión |
| `POST/PUT/DELETE /api/productos`, todo `/api/clientes` salvo el registro, el resto de `/api/ventas` | Solo ADMIN |

Cuando un paciente crea una venta, queda siempre a su nombre aunque envíe otro `clienteId`.

## Endpoints
Los tres recursos tienen los mismos 5 endpoints (`productos`, `clientes`, `ventas`):

| Método | Ruta | Acción | Respuesta |
| :--- | :--- | :--- | :--- |
| GET | `/api/productos` | Obtener todos | 200 + lista |
| GET | `/api/productos/{id}` | Buscar por ID | 200, o 404 si no existe |
| POST | `/api/productos` | Crear | 201 + registro creado (+ cabecera `Location`) |
| PUT | `/api/productos/{id}` | Actualizar | 200, o 404 si no existe |
| DELETE | `/api/productos/{id}` | Eliminar | 204, o 404 si no existe |

### Errores
Todos los errores tienen el mismo formato: `{ "estado": 400, "mensaje": "...", "errores": { "campo": "motivo" }, "fecha": "..." }`.

| Código | Cuándo |
| :--- | :--- |
| 400 | Datos inválidos (`errores` indica el campo) o regla de negocio incumplida |
| 401 | Sin token, token vencido o credenciales incorrectas |
| 403 | Sesión válida pero sin permiso (por ejemplo, un paciente llamando a `/api/clientes`) |
| 404 | El registro no existe |
| 409 | RUN, correo o código de servicio repetido |

### Campos y validaciones
- **Producto:** `codigo` (único), `nombre`, `descripcion`, `categoria`, `precio` (≥ 0), `stock` (≥ 0), `imagen` (opcional, clave como `"servicio1"`).
- **Cliente:** `run` (sin puntos ni guion, ej. `123456785`; único), `nombre`, `correo` (formato válido; único), `password` (4 a 72 caracteres; obligatoria al registrar, opcional al editar), `region`, `comuna`, `objetivo`. La respuesta incluye `id` y `rol`, y nunca la contraseña.
- **Venta:** `clienteId` (opcional; si viene debe existir), `total` (≥ 0), `estado` (`PENDIENTE` por defecto, `CONFIRMADA` o `CANCELADA`), `detalle` (texto con los servicios comprados). La `fecha` la pone siempre el servidor y no cambia al editar.

### Ejemplos (Postman o curl)
```
POST http://localhost:8080/api/auth/login
{ "correo": "admin@nutrivida.cl", "password": "admin1234" }

POST http://localhost:8080/api/productos            (Authorization: Bearer <token de ADMIN>)
{ "codigo": "SRV-005", "nombre": "Nutrición infantil", "descripcion": "Plan para niños", "categoria": "Control de peso", "precio": 24000, "stock": 10, "imagen": "servicio1" }

POST http://localhost:8080/api/clientes
{ "run": "123456785", "nombre": "Ana Pérez", "correo": "ana@gmail.com", "password": "1234", "region": "Región de La Araucanía", "comuna": "Temuco", "objetivo": "Control de peso" }

POST http://localhost:8080/api/ventas               (Authorization: Bearer <token>)
{ "total": 50000, "estado": "CONFIRMADA", "detalle": "[{\"productoId\":1,\"cantidad\":2}]" }
```

## Conectar con el front (React)
1. Con el backend corriendo, copia `frontend-conexion/api.js` a `src/services/api.js` del proyecto de React.
2. Usa las funciones donde antes se usaba solo el estado. Por ejemplo, en `TiendaContext.jsx`, para cargar el catálogo desde la base de datos:
```jsx
import { productosApi, productoDesdeApi, productoParaApi } from '../services/api';

useEffect(() => {
  productosApi.listar().then(lista => setProductos(lista.map(productoDesdeApi))).catch(() => {});
}, []);

const agregarProducto = async datos => {
  const creado = await productosApi.crear(productoParaApi(datos));
  setProductos(actual => [...actual, productoDesdeApi(creado)]);
};
```
   Si el backend no está encendido, el `catch` deja el catálogo local que ya tiene el front.
3. Para registrar pacientes usa `clientesApi.crear(datos)`; para entrar, `iniciarSesion(correo, password)` (guarda el token y lo envía solo en las siguientes peticiones; `cerrarSesion()` lo borra); y para confirmar el carrito `ventasApi.crear(ventaDesdeCarrito(carrito, productos))`, que requiere haber iniciado sesión. Los errores del backend llegan como `Error` con el mensaje del servidor y, en validaciones, `error.errores` por campo.
4. CORS ya permite `http://localhost:*` (el `npm run dev` de Vite usa el puerto 5173).

## Notas
- Define `JWT_SECRET` (mínimo 32 caracteres), `DB_PASSWORD` y `ADMIN_PASSWORD` como variables de entorno fuera de desarrollo; los valores por defecto de `application.properties` son solo para el equipo local.
- Tests: `./mvnw test`. Los tests de servicios y del token usan Mockito y DataFaker y no necesitan MySQL. El test que trae Spring (`NutrividaBackendApplicationTests`) levanta toda la aplicación, así que sí necesita MySQL encendido y las credenciales correctas.
- Las tablas llevan restricciones únicas (RUN, correo y código).
