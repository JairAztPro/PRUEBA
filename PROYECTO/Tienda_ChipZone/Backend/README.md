# ChipZone - Backend Spring Boot

Backend de la tienda online de articulos tecnologicos (curso Marcos de Desarrollo Web).
**Frontend y backend estan separados.**

```
Tienda_ChipZone/
├── Frontend/    tienda para el cliente (HTML, CSS, JS); consume la API con fetch
└── Backend/     este proyecto (Spring Boot)
    ├── ProductoController        API REST (JSON): lectura semana 6, CRUD semana 10
    ├── ProductoApiExceptionHandler  errores de la API como application/problem+json  semana 10
    ├── ProductoVistaController   panel Thymeleaf: lectura semana 7, CRUD con Post-Redirect-Get semana 10
    ├── ProductoService           logica compartida (lecturas readOnly; crear/actualizar/eliminar transaccionales)
    ├── ProductoMapper            entidad JPA -> DTO                semana 9
    ├── ProductoRepository        acceso a MySQL con Spring Data JPA
    ├── SecurityConfig / JwtConfig  panel con login y sesion; API con JWT   semanas 13-15
    ├── AuthController            registro e inicio de sesion de clientes   semanas 14-15
    └── db/migration (Flyway)     V1 a V8
```

## Requisitos
- JDK 21.
- **MySQL/MariaDB** con XAMPP (por defecto) o MySQL 8.4 en Docker (opcional). Ver "Base de datos".
- Puertos libres: `8080` (aplicacion) y `3306` (XAMPP) o `3307` (MySQL de Docker).
- Internet la primera vez (dependencias de Maven y CDN de Bootstrap).
- No hace falta Maven: se usa el wrapper (`mvnw`).

## Base de datos
**Flyway** manda sobre el esquema y Hibernate solo lo valida (`ddl-auto=validate`). La base se elige con un perfil;
en ambos casos se llama `bd_chipzone`.

| Migracion | Contenido |
|---|---|
| `V1__create_productos_tables.sql` | Tablas `productos`, `producto_imagenes`, `producto_etiquetas`, `producto_especificaciones` |
| `V2__seed_productos.sql` | Catalogo inicial: 47 productos |
| `V3__add_categorias_and_relationship.sql` | Tabla `categorias` y clave foranea `productos.categoria_id` |
| `V4__seed_productos_nuevos.sql` | Categoria `computadoras` y 6 productos nuevos (DJI, Apple, EcoFlow, ASUS ROG XREAL, Roadtrip, Echo Dot) |
| `V5__imagenes_locales.sql` | Fotos propias servidas por el backend en `/img/productos/` y limpieza de rutas `/images/...` inexistentes |
| `V6__productos_reales.sql` | 35 productos de ejemplo pasan a modelos reales (nombre, marca, precio, especificaciones y fotos); el producto 3 pasa a Kingston |
| `V7__productos_reales_restantes.sql` | Los productos 13, 31 y 39 pasan al modelo real de su foto (Lenovo, JBL y Antryx) |
| `V8__create_usuarios_y_roles.sql` | Tablas `app_users` y `app_user_roles` (roles `ROLE_CLIENTE` y `ROLE_ADMIN`) |

### Opcion A: XAMPP (perfil `xampp`, por defecto)
1. Iniciar MySQL en el panel de XAMPP.
2. Si la base no existe, crearla en phpMyAdmin:
   ```sql
   CREATE DATABASE bd_chipzone CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. Ejecutar la aplicacion sin configurar nada mas. Usa `localhost:3306`, usuario `root` sin clave.
   Si su XAMPP tiene otra clave, definir `DB_PASSWORD` (y `DB_USER` si no es `root`).

### Opcion B: Docker (perfil `docker`)
1. Crear el archivo de secretos local (no se sube a git) y editar sus claves:
   ```
   cp .env.example .env        (Windows: copy .env.example .env)
   ```
2. Levantar MySQL y esperar el estado `healthy`:
   ```
   docker compose up -d mysql
   docker compose ps
   ```
3. En la terminal donde se ejecute Maven o el JAR (mismos valores que `.env`):
   ```
   export SPRING_PROFILES_ACTIVE=docker      (PowerShell: $env:SPRING_PROFILES_ACTIVE='docker')
   export DB_USER='chipzone_app'             (PowerShell: $env:DB_USER='chipzone_app')
   export DB_PASSWORD='valor_de_su_env'      (PowerShell: $env:DB_PASSWORD='valor_de_su_env')
   ```

| Variable | XAMPP | Docker |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | (no definir) | `docker` |
| `DB_URL` | `jdbc:mysql://localhost:3306/bd_chipzone?serverTimezone=UTC` | `jdbc:mysql://127.0.0.1:3307/bd_chipzone?...` |
| `DB_USER` | `root` | obligatorio |
| `DB_PASSWORD` | (vacia) | obligatorio |

Verificar Flyway (phpMyAdmin o cliente MySQL):
```sql
SELECT installed_rank, version, description, success FROM flyway_schema_history ORDER BY installed_rank;
```
Con Docker: `docker compose exec mysql mysql -uchipzone_app -p bd_chipzone`.

## Cuentas y roles
| Rol | Quien | Como se crea | Puede |
|---|---|---|---|
| `CLIENTE` | Comprador de la tienda | Se registra en la tienda (`Mi cuenta`) | Iniciar sesion, ver su cuenta y pagar en el carrito |
| `ADMIN` | Administrador | Al arrancar el backend, con variables de entorno | Entrar al panel `/admin` y crear, editar o eliminar productos |

Una cuenta tiene un solo rol: el administrador usa una cuenta de cliente aparte si quiere comprar.
Las contraseñas se guardan solo como hash BCrypt.

| Variable | Uso |
|---|---|
| `CHIPZONE_ADMIN_USER` | Usuario del panel. Por defecto: `admin`. |
| `CHIPZONE_ADMIN_PASSWORD` | Clave del panel (12 a 72 caracteres). Solo se necesita la primera vez: si la cuenta ya existe, no se modifica. |
| `CHIPZONE_JWT_SECRET_B64` | Opcional. Clave de 32 bytes en Base64 para firmar los tokens. Si no se define, se usa una clave temporal y los clientes deben volver a iniciar sesion cada vez que se reinicia el backend. |

## Ejecucion (desde la carpeta que contiene `pom.xml`)
La primera vez, crear la cuenta del panel (PowerShell; la clave no se muestra en pantalla):
```powershell
$p = Read-Host 'Clave del administrador' -AsSecureString
$env:CHIPZONE_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $p).Password
.\mvnw.cmd spring-boot:run
```
En el log debe aparecer `Cuenta 'admin' del panel creada con rol ADMIN.` Las siguientes veces basta con:
```
.\mvnw.cmd spring-boot:run        (Windows)
./mvnw spring-boot:run            (macOS / Linux)
```
Para fijar la clave de los tokens (opcional), antes de arrancar:
```powershell
$b = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create(); $rng.GetBytes($b); $rng.Dispose()
$env:CHIPZONE_JWT_SECRET_B64 = [Convert]::ToBase64String($b)
```

## Rutas
| Ruta | Tipo | Descripcion |
|---|---|---|
| `POST /api/v1/auth/registro` | API JSON | Crea una cuenta CLIENTE (201; 400 datos invalidos; 409 correo ya registrado). Publica |
| `POST /api/v1/auth/login` | API JSON | Devuelve `access_token` (JWT, 2 horas) con `{"username","password"}` (200; 401). Publica |
| `GET /api/v1/auth/yo` | API JSON | Datos de la cuenta del token (`Authorization: Bearer <token>`; 401 sin token) |
| `/api/v1/productos` | API JSON | Lista; admite `q` (nombre o marca) y `categoria`. Publica |
| `/api/v1/productos/{id}` | API JSON | Detalle (404 si no existe, 400 si el id no es numerico) |
| `POST /api/v1/productos` | API JSON | Crea (201 + `Location`; 400 datos invalidos; 409 nombre duplicado) |
| `PUT /api/v1/productos/{id}` | API JSON | Actualiza (200; 400; 404; 409) |
| `DELETE /api/v1/productos/{id}` | API JSON | Elimina (204; 404) |
| POST, PUT y DELETE de productos | API JSON | Solo con token de ADMIN: 401 sin token, 403 con token de CLIENTE |
| `/login` | Vista Thymeleaf | Inicio de sesion del panel |
| `POST /logout` | Formulario | Cierra la sesion del panel (con token CSRF) |
| `/admin/**` | Vista Thymeleaf | Solo ADMIN: sin sesion redirige a `/login`; un CLIENTE recibe 403 |
| `/admin/productos` | Vista Thymeleaf | Listado con busqueda por GET |
| `/admin/productos/{id}` | Vista Thymeleaf | Detalle con `th:object` |
| `/admin/productos/nuevo` | Vista Thymeleaf | Formulario de alta |
| `POST /admin/productos` | Formulario | Crea y redirige al detalle (Post-Redirect-Get) |
| `/admin/productos/{id}/editar` | Vista Thymeleaf | Formulario de edicion |
| `POST /admin/productos/{id}` | Formulario | Actualiza y redirige al detalle |
| `POST /admin/productos/{id}/eliminar` | Formulario | Elimina (con confirmacion en JS) y redirige al listado |
| `/`, `/portal` | Redireccion | 302 a `/admin/productos` (o a `/login` sin sesion) |
| `/actuator/health` | Salud | `{"status":"UP"}` |

## Conectar el frontend
1. Levantar el backend (puerto 8080).
2. Abrir `Frontend/html/productos-api.html` con Live Server (puerto 5500).
3. En el JS del frontend, llamar a la API con la URL completa:
```js
const API_URL = "http://localhost:8080";
const respuesta = await fetch(`${API_URL}/api/v1/productos?q=ryzen&categoria=gaming`);
if (!respuesta.ok) throw new Error(`HTTP ${respuesta.status}`);
const productos = await respuesta.json();
```
Campos de cada producto: `id`, `nombre`, `nombreCompleto`, `marca`, `categoria`, `precio`,
`descuento`, `stock`, `resumen`, `descripcion`, `imagenes`, `etiquetas`, `especificaciones`.

Las escrituras (POST/PUT/DELETE) exigen el token de una cuenta ADMIN; se usan desde Postman o curl. Ejemplo de cuerpo JSON (`nombre`, `marca`, `categoria`, `precio` y `stock` son obligatorios;
`marca` y `categoria` se guardan en minusculas; `nombreCompleto` vacio usa el nombre):
```json
{"nombre":"Mouse Nuevo","marca":"msi","categoria":"accesorios","precio":89,"descuento":10,"stock":true,
 "imagenes":["https://ejemplo.com/mouse.jpg"],"etiquetas":["RGB"],
 "especificaciones":[{"clave":"Conexion","valor":"USB"}]}
```
Los errores de la API (400, 404, 409) responden con `application/problem+json`.

Para probar las escrituras con token desde PowerShell, seguir la seccion 7 del `README.md` principal.

CORS permite a la tienda (puertos 5500 y 5501 de Live Server) leer, iniciar sesion y enviar el token.
Para otro origen, cambiar `chipzone.cors.origins` en `application.properties`.

## Estructura
- `controller/`: `ProductoController` (API), `ProductoVistaController` (vistas), `PortalController`.
- `entity/` (`Producto`, `Especificacion`; sin setters), `repository/ProductoRepository`, `mapper/ProductoMapper` y `service/ProductoService`: datos en MySQL.
- `dto/`: `ProductoDto` (salida), `ProductoInputDto` (entrada JSON, con restricciones Bean Validation) y `ProductoFormDto` (texto del formulario HTML, con restricciones de forma).
- `exception/`: `InvalidProductoDataException` (400), `ProductoNotFoundException` (404), `DuplicateProductoNombreException` (409).
- `config/SecurityConfig` (dos cadenas: API con JWT y panel con formulario, CORS y BCrypt), `config/JwtConfig` (firma y validacion HS256).
- `security/`: `UserAccount`, `UserAccountRepository`, `JpaUserDetailsService`, `RegistroService`, `TokenService`, `AdminSeeder` y DTO de autenticacion.
- `controller/AuthController`, `controller/LoginController`, `web/GlobalViewModel` (estado de sesion para las vistas).
- `bootstrap/StartupReporter`. `resources/db/migration/`: scripts de Flyway.
- `templates/`: `fragments/layout.html` (head, cabecera con sesion, pie), `auth/login`, `productos/lista`, `productos/detalle`, `productos/formulario`, `error/4xx`.
- `ValidationMessages.properties`: mensajes de Bean Validation (`{producto.*}`). `messages.properties`: textos reutilizables. `static/css/panel.css`: estilos del panel. `static/js/site.js`: confirmacion antes de eliminar.

## Temas de las guias aplicados
- Semana 5: Spring Boot, `application.properties`, perfiles, `StartupReporter`, `/actuator/health`, JAR.
- Semana 6: `@RestController`, `@RequestParam`, `@PathVariable`, DTO, servicio, estados 400/404/405, MockMvc, consumo con `fetch`.
- Semana 9: MySQL en Docker (`compose.yaml`, `.env`), JPA/Hibernate, Spring Data JPA, Flyway (V1/V2), `ProductoMapper`,
  servicio `@Transactional(readOnly = true)`, pruebas web aisladas con `@MockitoBean` y pruebas de persistencia contra MySQL real.
- Semana 10: CRUD completo en vistas (Post-Redirect-Get, mensajes flash) y en la API (201/200/204/400/404/409 con `ProblemDetail`),
  `ProductoInputDto`, excepciones de negocio, escrituras `@Transactional` con dirty checking y pruebas CRUD contra la base real.
- Semana 11: Jakarta Bean Validation (`spring-boot-starter-validation`, imports `jakarta.validation.*`) en lugar de la validacion manual:
  `@Valid` en la API (400 `application/problem+json` con el atributo `errors` por campo) y en el formulario (`@Valid` + `BindingResult`,
  `th:errors`, `is-invalid` y `aria-invalid`, sin perder lo escrito); `@Validated` en el servicio, que conserva solo la normalizacion y las
  reglas que dependen de datos (nombre unico, especificacion completa). **No se aplico** la parte de relacion `ManyToOne`/V3 de la guia:
  `categoria` ya es una columna de `productos` desde V1, por lo que no hay `Category`, `CategoryDto` ni consultas N+1 que resolver.
- Semana 13: Spring Security en el panel: `/login` propio, logout por POST, CSRF en todos los formularios y `/admin/**` solo para ADMIN; la tienda sigue publica.
- Semana 14: usuarios persistentes (`app_users`, `app_user_roles`, V8), `JpaUserDetailsService`, `DaoAuthenticationProvider` y BCrypt; registro de clientes y cuenta ADMIN creada por variables de entorno.
- Semana 15: JWT HS256 para la API (`NimbusJwtEncoder`/`NimbusJwtDecoder`, validacion de emisor, audiencia, duracion y roles), sin sesion; la tienda guarda el token y lo envia en `Authorization`.
- Semana 16: base de pruebas separada (`bd_chipzone_test`), pruebas de seguridad de extremo a extremo y JAR `chipzone.jar`.
- Semana 7: `@Controller` + `Model`, `th:each`, `th:if/unless`, `th:text`, `th:value`, `th:href`, `th:object`/`*{}`,
  fragmentos, mensajes `#{}`, pagina de error 4xx, busqueda por GET.

## Pruebas
Las pruebas usan su propia base, `bd_chipzone_test`, nunca `bd_chipzone`. Con XAMPP encendido no hay que preparar nada:
la base se crea sola la primera vez y Flyway aplica V1 a V8.
```
.\mvnw.cmd clean test        (Windows)
./mvnw clean test            (macOS / Linux)
```
Con Docker u otro servidor, definir antes `CHIPZONE_TEST_DB_URL` (por ejemplo
`jdbc:mysql://127.0.0.1:3307/bd_chipzone_test?serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false`),
`DB_USER` y `DB_PASSWORD`; la base `bd_chipzone_test` debe existir y el usuario debe tener permisos sobre ella.

- `ProductoFormDtoTests`, `ProductoInputDtoValidationTests` y `ProductoFormDtoValidationTests`: pruebas unitarias puras.
- `ProductoVistaTests`, `WebRoutesTests`, `WebSecurityTests` y `ApiSecurityTests`: `@WebMvcTest` con servicios simulados y la
  configuracion de seguridad real (tokens firmados con la clave de prueba); no usan base de datos.
- `ProductoPersistenceIntegrationTests`, `ProductoCrudIntegrationTests`, `ProductoServiceTests`, `SeguridadIntegrationTests` y
  `ChipZoneApplicationTests`: `@SpringBootTest` con el perfil `test` contra `bd_chipzone_test`. Las que escriben usan
  `@Transactional` y hacen rollback: el catalogo de 53 productos no cambia y las cuentas de prueba no quedan guardadas.

Los reportes quedan en `target/surefire-reports/`.

## Empaquetado
```
.\mvnw.cmd clean package
java -jar target/chipzone.jar                                  (XAMPP)
java -jar target/chipzone.jar --spring.profiles.active=docker   (Docker)
```
`clean package` tambien ejecuta las pruebas, asi que necesita la base encendida.

## Alcance actual
Catalogo en MySQL versionado con Flyway, CRUD en el panel y en la API, cuentas de clientes y del administrador.
El panel y las escrituras de la API exigen una cuenta ADMIN. El carrito se guarda en el navegador y el pago es simulado:
todavia no se registran pedidos en la base de datos.

## Matriz de pruebas (registrar resultado real)
| ID | Procedimiento | Esperado | Resultado real | Estado | Correccion |
|---|---|---|---|---|---|
| CP-01 | `java --version` | JDK activo (21) | | | |
| CP-02 | `mvnw spring-boot:run` | Tomcat escucha en 8080 | | | |
| CP-03 | `/actuator/health` | 200 y `{"status":"UP"}` | | | |
| CP-04 | Log de inicio | "chipzone disponible en http://localhost:8080" | | | |
| CP-05 | `mvnw clean test` (con MySQL encendido) | BUILD SUCCESS, 0 fallos | | | |
| CP-06 | `clean package` y `java -jar target/chipzone.jar` | JAR inicia y responde | | | |
| CP-07 | Perfil `docker`, luego sin perfil | Conecta a Docker y luego a XAMPP | | | |
| CP-08 | `git status` | Sin `target`, secretos ni archivos del IDE | | | |
| S6-01 | GET /api/v1/productos | 200 y 53 productos | | | |
| S6-02 | GET /api/v1/productos?q=ryzen | 1 producto, id 4 | | | |
| S6-03 | GET /api/v1/productos?q=ZZZ | 200 y lista vacia | | | |
| S6-04 | GET /api/v1/productos/2 | 200 RTX 4060 Gaming | | | |
| S6-05 | GET /api/v1/productos/999 | 404 | | | |
| S6-06 | GET /api/v1/productos/abc | 400 | | | |
| S6-07 | q de 61 caracteres | 400 | | | |
| S6-08 | DELETE /api/v1/productos (sobre la coleccion) | 405 | | | |
| S6-09 | `productos-api.html` (Live Server :5500) con backend encendido | Lista los 53 productos (CORS correcto) | | | |
| S6-10 | Misma pagina con backend apagado | Mensaje de error y boton habilitado | | | |
| S7-01 | GET /admin/productos | 47 filas; en "Ver codigo fuente" no hay `th:*` | | | |
| S7-02 | GET /admin/productos?q=ryzen | 1 fila y campo con "ryzen" | | | |
| S7-03 | GET /admin/productos?q=zzz | Estado vacio y "0 producto(s)" | | | |
| S7-04 | GET /admin/productos?categoria=accesorios | 17 filas | | | |
| S7-05 | GET /admin/productos/2 | Detalle de RTX 4060 con S/ 749 | | | |
| S7-06 | GET /admin/productos/999 | Vista 4xx y estado 404 | | | |
| S7-07 | q de 61 caracteres en /admin/productos | 400 | | | |
| S7-08 | GET / | 302 a /admin/productos | | | |
| S7-09 | 320, 768 y 1280 px | Sin desplazamiento horizontal | | | |
| S7-10 | Tab / Shift+Tab y "Saltar al contenido" | Foco visible | | | |
| S7-11 | Zoom 200 % | Contenido legible y operable | | | |
| S10-01 | POST /api/v1/productos con JSON valido | 201, cabecera `Location` y producto con id nuevo | | | |
| S10-02 | POST con `nombre` vacio o `precio` 0 | 400 `application/problem+json` | | | |
| S10-03 | POST con un nombre ya existente (otra mayuscula) | 409 | | | |
| S10-04 | PUT /api/v1/productos/{id} y luego GET del mismo id | 200 y datos actualizados | | | |
| S10-05 | DELETE /api/v1/productos/{id} y luego GET | 204 y luego 404 | | | |
| S10-06 | PUT/DELETE de un id inexistente | 404 `application/problem+json` | | | |
| S10-07 | /admin/productos/nuevo: registrar un producto valido | Redirige al detalle con mensaje verde | | | |
| S10-08 | Mismo formulario con nombre repetido | Vuelve al formulario con el error y los datos escritos | | | |
| S10-09 | Editar un producto desde el listado | Formulario precargado; al guardar, mensaje de exito | | | |
| S10-10 | Eliminar desde el listado | Aparece confirmacion; al aceptar, vuelve al listado con mensaje | | | |
| S11-01 | POST /api/v1/productos con cuerpo `{}` | 400 `application/problem+json` con `errors` para nombre, marca, categoria, precio y stock | | | |
| S11-02 | POST con `precio` 0, `descuento` 101 e imagen `javascript:alert(1)` | 400 con un mensaje por campo (`precio`, `descuento`, `imagenes[0]`) | | | |
| S11-03 | PUT con `nombre` vacio | 400 con `errors.nombre`; el producto no cambia | | | |
| S11-04 | /admin/productos/nuevo: enviar el formulario vacio | Vuelve al formulario con un mensaje junto a cada campo obligatorio y alerta de resumen | | | |
| S11-05 | Formulario con precio 0 y nombre escrito | Error en precio; el nombre y el resto de lo escrito se conservan | | | |
| S11-06 | Formulario con una especificacion sin `:` | Error junto al campo Especificaciones tecnicas | | | |
| S11-07 | Formulario con nombre repetido | Error junto al campo Nombre y datos conservados | | | |
| S11-08 | Lector de pantalla / teclado en un campo invalido | `aria-invalid="true"` y el mensaje enlazado con `aria-describedby`; no depende solo del color | | | |
| S11-09 | Crear un producto valido, reiniciar la aplicacion y abrirlo | Sigue en el listado | | | |
| S13-01 | Abrir /admin/productos sin sesion | Redirige a /login | | | |
| S13-02 | /login con clave incorrecta | Vuelve a /login con "El usuario o la contraseña no son correctos" | | | |
| S13-03 | /login con la cuenta ADMIN | Entra al panel; la cabecera muestra "Administrador: admin" y "Cerrar sesión" | | | |
| S13-04 | "Cerrar sesión" | Vuelve a /login con "La sesión se cerró correctamente" | | | |
| S13-05 | Tienda (Live Server) sin sesion | El catalogo carga igual (la API de productos es publica) | | | |
| S14-01 | Primer arranque con `CHIPZONE_ADMIN_PASSWORD` | Log "Cuenta 'admin' del panel creada con rol ADMIN"; en `app_users` la clave empieza con `$2` | | | |
| S14-02 | Tienda, Mi cuenta: crear cuenta | Queda con la sesion iniciada; en `app_user_roles` aparece `ROLE_CLIENTE` | | | |
| S14-03 | Crear otra cuenta con el mismo correo en mayusculas | "Ya existe una cuenta con ese correo." | | | |
| S14-04 | /login del panel con la cuenta de cliente | 403 "Su cuenta no tiene permiso para entrar al panel" | | | |
| S15-01 | POST /api/v1/auth/login con datos correctos | 200 con `access_token`, `token_type` Bearer y `expires_in` 7200 | | | |
| S15-02 | DELETE /api/v1/productos/{id} sin token / con token CLIENTE / con token ADMIN | 401 / 403 / 204 | | | |
| S15-03 | Tienda: iniciar sesion y abrir Mi cuenta | Muestra nombre, correo y "Cliente" (datos de GET /api/v1/auth/yo) | | | |
| S15-04 | Carrito: pagar sin sesion | Pide iniciar sesion o crear cuenta | | | |
| S15-05 | Tienda: iniciar sesion con la cuenta ADMIN | Rechazada: "Esta cuenta es del panel de administración" | | | |
| S16-01 | `mvnw clean test` | BUILD SUCCESS; existe la base `bd_chipzone_test` y `bd_chipzone` no cambia | | | |
| S16-02 | `mvnw clean package` y `java -jar target/chipzone.jar` | El JAR arranca y responde en 8080 | | | |

## Creditos
Bootstrap 5.3.8 via CDN. Imagenes de sitios de los fabricantes y tiendas (enlaces remotos).