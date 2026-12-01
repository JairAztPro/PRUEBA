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
- Para el despliegue completo: Docker Desktop (Engine + Compose v2) y Python 3. Node 22+ solo para `scripts/check_local.py`.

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
1. Generar las claves locales (crea `.env`, ignorado por Git; nunca lo sobrescribe):
   ```
   python scripts/init_env.py
   ```
2. Levantar MySQL 8.4 y esperar el estado `healthy`:
   ```
   docker compose up -d --wait mysql
   docker compose ps
   ```
3. Cargar `.env` en la terminal donde se ejecute Maven o el JAR (PowerShell; no muestra las claves):
   ```powershell
   Get-Content .env | Where-Object { $_ -match '^[A-Z0-9_]+=' } | ForEach-Object { $k, $v = $_ -split '=', 2; Set-Item "env:$k" $v }
   $env:SPRING_PROFILES_ACTIVE = 'docker'
   ```
   Las variables valen solo en esa terminal. Comprobar con `echo $env:DB_USER` (debe decir `chipzone_app`).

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
| `POST /api/v1/auth/login` | API JSON | Devuelve `access_token` (JWT, 15 minutos) con `{"username","password"}` (200; 401). Publica |
| `GET /api/v1/auth/yo` | API JSON | Datos de la cuenta del token (`Authorization: Bearer <token>`; 401 sin token) |
| `/api/v1/productos` | API JSON | Lista; admite `q` (nombre o marca) y `categoria`. Publica |
| `GET /api/v1/productos/resumen` | API JSON | Total y cantidad por categoria. Exige token de CLIENTE o ADMIN (401 sin token) |
| `/api/v1/productos/{id}` | API JSON | Detalle (404 si no existe, 400 si el id no es numerico) |
| `POST /api/v1/productos` | API JSON | Crea (201 + `Location`; 400 datos invalidos; 409 nombre duplicado) |
| `PUT /api/v1/productos/{id}` | API JSON | Actualiza (200; 400; 404; 409) |
| `DELETE /api/v1/productos/{id}` | API JSON | Elimina (204; 404) |
| POST, PUT y DELETE de productos | API JSON | Solo con token de ADMIN: 401 sin token, 403 con token de CLIENTE |
| `/login` | Vista Thymeleaf | Inicio de sesion del panel |
| `/perfil` | Vista Thymeleaf | "Mi sesion": usuario y rol. Cualquier cuenta con sesion; sin sesion redirige a `/login` |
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
- `controller/AuthController`, `controller/LoginController`, `controller/PerfilController`, `web/GlobalViewModel` (estado de sesion para las vistas).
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
  reglas que dependen de datos (nombre unico, especificacion completa). La relacion `ManyToOne` con `Categoria` llega en V3
  (`categorias` + clave foranea) y las consultas usan `@EntityGraph`/`join fetch` para evitar N+1.
- Semana 13: Spring Security en el panel: `/login` propio, logout por POST, CSRF en todos los formularios y `/admin/**` solo para ADMIN; la tienda sigue publica.
- Semana 14: usuarios persistentes (`app_users`, `app_user_roles`, V8), `JpaUserDetailsService`, `DaoAuthenticationProvider` y BCrypt; registro de clientes y cuenta ADMIN creada por variables de entorno.
- Semana 15: JWT HS256 para la API (`NimbusJwtEncoder`/`NimbusJwtDecoder`, validacion de emisor, audiencia, duracion y roles), sin sesion; la tienda guarda el token y lo envia en `Authorization`.
- Semana 16: base de pruebas separada (`bd_chipzone_test`), pruebas de seguridad de extremo a extremo y JAR `chipzone.jar`.
- Guia integradora (semana 17): reglas de dominio en la entidad (`ProductoRules`) probadas sin Spring; filtro de la tienda como
  modulo puro que ignora tildes (`Frontend/js/filtro.js`) con pruebas de Node; prueba HTTP real con servidor en puerto aleatorio
  (`HttpIntegrationTests`); smoke test contra la instancia encendida (`scripts/smoke.py`); claves generadas (`scripts/init_env.py`);
  imagen Docker en dos etapas con usuario no root y `compose.deploy.yaml`; cookie `Secure` y direccion de escucha configurables;
  token de la tienda solo en `sessionStorage` (15 minutos); respaldo y operacion documentados.
- Semana 7: `@Controller` + `Model`, `th:each`, `th:if/unless`, `th:text`, `th:value`, `th:href`, `th:object`/`*{}`,
  fragmentos, mensajes `#{}`, pagina de error 4xx, busqueda por GET.

## Pruebas
Las pruebas usan su propia base, `bd_chipzone_test`, nunca `bd_chipzone`. Con XAMPP encendido no hay que preparar nada:
la base se crea sola la primera vez y Flyway aplica V1 a V8.
```
.\mvnw.cmd clean verify      (Windows)
./mvnw clean verify          (macOS / Linux)
```
Resultado esperado: 121 pruebas, 0 fallos. Verificacion rapida sin Spring ni base: `python scripts/check_local.py`
(reglas de dominio con el JDK, filtro con Node, sintaxis de JS, Python, `pom.xml` y compose).
Con Docker u otro servidor, definir antes `CHIPZONE_TEST_DB_URL` (por ejemplo
`jdbc:mysql://127.0.0.1:3307/bd_chipzone_test?serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false`),
`DB_USER` y `DB_PASSWORD`. El MySQL de `compose.yaml` crea `bd_chipzone_test` y da permisos al usuario al inicializar
un volumen nuevo (`docker/mysql-init/01-bd-pruebas.sh`).

- `ProductoRulesTest`, `ProductoFormDtoTests`, `ProductoInputDtoValidationTests` y `ProductoFormDtoValidationTests`: pruebas unitarias puras.
- `HttpIntegrationTests`: levanta Tomcat en un puerto aleatorio y hace peticiones HTTP reales con `java.net.http.HttpClient`
  (tokens reales, 401/403/400/201/200/204/404, login web con cookie y CSRF, logout). No usa rollback: borra lo que crea.
- `ProductoVistaTests`, `WebRoutesTests`, `WebSecurityTests` y `ApiSecurityTests`: `@WebMvcTest` con servicios simulados y la
  configuracion de seguridad real (tokens firmados con la clave de prueba); no usan base de datos.
- `ProductoPersistenceIntegrationTests`, `ProductoCrudIntegrationTests`, `ProductoServiceTests`, `SeguridadIntegrationTests` y
  `ChipZoneApplicationTests`: `@SpringBootTest` con el perfil `test` contra `bd_chipzone_test`. `SeguridadIntegrationTests` incluye
  el flujo completo con tokens reales: crear por API (201 y `Location`), ver el mismo id en la API y en el panel, editar (200),
  eliminar (204) y luego 404; ademas 400 por cuerpo vacio, 409 por nombre repetido y el resumen del catalogo. Las que escriben usan
  `@Transactional` y hacen rollback: el catalogo de 53 productos no cambia y las cuentas de prueba no quedan guardadas.

Los reportes quedan en `target/surefire-reports/`.

## Empaquetado
```
.\mvnw.cmd clean verify
java -jar target/chipzone.jar                                  (XAMPP)
java -jar target/chipzone.jar --spring.profiles.active=docker   (MySQL de Docker; requiere las variables de .env)
```
`clean verify` ejecuta las pruebas y genera el JAR, asi que necesita la base encendida.

## Despliegue con Docker
- `Dockerfile` en dos etapas: `maven:3.9-eclipse-temurin-21` compila; `eclipse-temurin:21-jre` ejecuta solo el JAR con el
  usuario `10001` (no root). La imagen no ejecuta las pruebas: necesitan MySQL, que no existe durante la construccion; por eso
  `mvnw clean verify` va antes (README principal, seccion 8 b).
- `compose.yaml` (MySQL 8.4, puerto 3307 solo en `127.0.0.1`, volumen `chipzone_mysql_data`, healthcheck) +
  `compose.deploy.yaml` (aplicacion en `127.0.0.1:8080`, espera a que MySQL este sano, `BIND_ADDRESS=0.0.0.0` dentro del contenedor).
- Las claves vienen de `.env` (generado por `scripts/init_env.py`), nunca de la imagen ni del repositorio.

## Operacion
- **Persistencia:** `down` y luego `up -d --wait`: las cuentas y los productos siguen (volumen `chipzone_mysql_data`).
  `down` conserva el volumen; `down -v` lo borra (solo si se quiere empezar de cero).
- **Respaldo:** ver README principal, seccion 10. Probar la restauracion en una base aparte antes de necesitarla.
- **Cambios de estructura:** siempre una migracion nueva (`V9__...`); nunca editar una aplicada (checksum de Flyway).
- **Git:** `.env`, `target/` y `respaldo_*.sql` estan en `.gitignore`. Una clave subida por error se cambia, no basta con borrarla.
- **Configuracion por entorno:** `BIND_ADDRESS` (por defecto `127.0.0.1`), `COOKIE_SECURE` (poner `true` con HTTPS),
  `CHIPZONE_JWT_SECRET_B64`, `CHIPZONE_ADMIN_PASSWORD`, `DB_*`. El mismo JAR sirve en todos los entornos sin recompilar.

## Hacia un servidor real (no realizado)
El proyecto esta preparado para laboratorio local: puertos publicados solo en `127.0.0.1`. Para exponerlo en Internet faltaria:
proxy inverso con HTTPS (Nginx o Caddy) y `COOKIE_SECURE=true`; base de datos privada; gestion de secretos; limite de intentos de
login; revocacion de tokens (hoy un token vale hasta vencer, 15 minutos); registro de pedidos; auditoria, monitoreo, respaldos
automaticos y revision de vulnerabilidades de dependencias. JWT HS256 y el registro propio de cuentas se eligieron por fines
didacticos; no sustituyen un proveedor de identidad.

## Alcance actual
Catalogo en MySQL versionado con Flyway, CRUD en el panel y en la API, cuentas de clientes y del administrador,
despliegue local con Docker Compose.
El panel y las escrituras de la API exigen una cuenta ADMIN. El carrito se guarda en el navegador y el pago es simulado:
todavia no se registran pedidos en la base de datos.

## Matriz de pruebas (registrar resultado real)
Las filas con resultado se comprobaron a mano el 29 y 30 de noviembre de 2026 (las S17, el 30/11 con Docker Desktop 29.9.3, Python 3.13 y Node 24). Las filas vacias no tienen prueba manual
registrada; la mayoria tambien esta cubierta por las pruebas automaticas (`mvnw clean test`).

| ID | Procedimiento | Esperado | Resultado real | Estado | Correccion |
|---|---|---|---|---|---|
| CP-01 | `java --version` | JDK activo (21) | 29/11: Maven compila y ejecuta con Java 21.0.5 (`JAVA_HOME` en jdk-21) | OK |  |
| CP-02 | `mvnw spring-boot:run` | Tomcat escucha en 8080 | 30/11: "Tomcat started on port 8080" | OK |  |
| CP-03 | `/actuator/health` | 200 y `{"status":"UP"}` | | | |
| CP-04 | Log de inicio | "chipzone disponible en http://localhost:8080" | 30/11: aparece "chipzone disponible en http://localhost:8080" | OK |  |
| CP-05 | `mvnw clean test` (con MySQL encendido) | BUILD SUCCESS, 0 fallos | 30/11: 113 pruebas, 0 fallos, BUILD SUCCESS | OK | 29/11: 1 fallo en `WebSecurityTests` (la redireccion es `/login` relativa); se corrigio la prueba |
| CP-06 | `clean package` y `java -jar target/chipzone.jar` | JAR inicia y responde | 30/11: `chipzone.jar` arranca (Java 25.0.2) y el panel responde | OK | La terminal quedo en modo seleccion y pauso el proceso; se reanudo con Enter |
| CP-07 | Perfil `docker`, luego sin perfil | Conecta a Docker y luego a XAMPP | | | |
| CP-08 | `git status` | Sin `target`, secretos ni archivos del IDE | | | |
| S6-01 | GET /api/v1/productos | 200 y 53 productos | | | |
| S6-02 | GET /api/v1/productos?q=ryzen | 1 producto, id 4 | | | |
| S6-03 | GET /api/v1/productos?q=ZZZ | 200 y lista vacia | | | |
| S6-04 | GET /api/v1/productos/2 | 200 RTX 4060 Gaming | | | |
| S6-05 | GET /api/v1/productos/999 | 404 | | | |
| S6-06 | GET /api/v1/productos/abc | 400 | 30/11: `/api/v1/productos/<id>` (texto en lugar de numero) responde 400 | OK |  |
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
| S10-01 | POST /api/v1/productos con JSON valido | 201, cabecera `Location` y producto con id nuevo | 29/11: POST con token ADMIN crea el id 64 (201) | OK |  |
| S10-02 | POST con `nombre` vacio o `precio` 0 | 400 `application/problem+json` | | | |
| S10-03 | POST con un nombre ya existente (otra mayuscula) | 409 | 30/11: repetir "Producto de prueba API" responde 409 | OK |  |
| S10-04 | PUT /api/v1/productos/{id} y luego GET del mismo id | 200 y datos actualizados | | | |
| S10-05 | DELETE /api/v1/productos/{id} y luego GET | 204 y luego 404 | 29/11: DELETE del id 64 responde 204 y el GET siguiente 404 | OK |  |
| S10-06 | PUT/DELETE de un id inexistente | 404 `application/problem+json` | | | |
| S10-07 | /admin/productos/nuevo: registrar un producto valido | Redirige al detalle con mensaje verde | 30/11: "Prueba S16" registrada; redirige al detalle (id 65) con "Producto registrado correctamente" | OK |  |
| S10-08 | Mismo formulario con nombre repetido | Vuelve al formulario con el error y los datos escritos | | | |
| S10-09 | Editar un producto desde el listado | Formulario precargado; al guardar, mensaje de exito | | | |
| S10-10 | Eliminar desde el listado | Aparece confirmacion; al aceptar, vuelve al listado con mensaje | 30/11: aparece la confirmacion; el id 65 ya no esta en la tabla `productos` | OK |  |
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
| S13-03 | /login con la cuenta ADMIN | Entra al panel; la cabecera muestra "Administrador: admin" y "Cerrar sesión" | 29/11: entra al panel; la cabecera muestra "Administrador: admin" y "Cerrar sesión" | OK |  |
| S13-04 | "Cerrar sesión" | Vuelve a /login con "La sesión se cerró correctamente" | 30/11: vuelve a `/login?logout` con "La sesión se cerró correctamente" | OK | Los campos del login salian en rojo antes de escribir; se agrego texto de ejemplo |
| S13-05 | Tienda (Live Server) sin sesion | El catalogo carga igual (la API de productos es publica) | 29/11: el catalogo carga y se agregan productos al carrito sin sesion | OK |  |
| S14-01 | Primer arranque con `CHIPZONE_ADMIN_PASSWORD` | Log "Cuenta 'admin' del panel creada con rol ADMIN"; en `app_users` la clave empieza con `$2` | 29/11: log "Cuenta 'admin' del panel creada con rol ADMIN." | OK |  |
| S14-02 | Tienda, Mi cuenta: crear cuenta | Queda con la sesion iniciada; en `app_user_roles` aparece `ROLE_CLIENTE` | 29/11: cuenta de cliente creada; inicia sesion en tienda, panel y API | OK |  |
| S14-03 | Crear otra cuenta con el mismo correo en mayusculas | "Ya existe una cuenta con ese correo." | | | |
| S14-04 | /login del panel con la cuenta de cliente | 403 "Su cuenta no tiene permiso para entrar al panel" | 30/11: 403 con "Su cuenta no tiene permiso para entrar al panel" | OK | El 403 mostraba enlaces del panel a un cliente; ahora solo "Mi sesión" y "Cerrar sesión y usar otra cuenta" |
| S15-01 | POST /api/v1/auth/login con datos correctos | 200 con `access_token`, `token_type` Bearer y `expires_in` 900 (desde 30/11; antes 7200) | 29/11: tokens de cliente y admin obtenidos (441 y 414 caracteres) | OK |  |
| S15-02 | DELETE /api/v1/productos/{id} sin token / con token CLIENTE / con token ADMIN | 401 / 403 / 204 | 29/11: 401 / 403 / 204 sobre el id 64 | OK | 1er intento con 401 del cliente: la clave llego vacia al pegar varias lineas; se pidieron los tokens linea por linea |
| S15-03 | Tienda: iniciar sesion y abrir Mi cuenta | Muestra nombre, correo y "Cliente" (datos de GET /api/v1/auth/yo) | 30/11 (Docker): registro de `prueba@chipzone.test`; Mi cuenta muestra nombre, correo y "Cliente" | OK |  |
| S15-04 | Carrito: pagar sin sesion | Pide iniciar sesion o crear cuenta | 29/11: alerta "Inicia sesión o crea una cuenta para finalizar tu compra." | OK |  |
| S15-05 | Tienda: iniciar sesion con la cuenta ADMIN | Rechazada: "Esta cuenta es del panel de administración" | 30/11: el formulario rechaza `admin` antes de llamar a la API ("Ingresa tu correo registrado."); no se guarda token. El rechazo por rol (`sesion.js`) no es alcanzable desde la pantalla porque ninguna cuenta ADMIN usa correo | OK |  |
| S16-01 | `mvnw clean test` | BUILD SUCCESS; existe la base `bd_chipzone_test` y `bd_chipzone` no cambia | 30/11: BUILD SUCCESS (113); Flyway creo `bd_chipzone_test` y aplico V1 a V8 en ella | OK |  |
| S16-02 | `mvnw clean package` y `java -jar target/chipzone.jar` | El JAR arranca y responde en 8080 | 30/11: `chipzone.jar` generado y en ejecucion; el panel responde | OK |  |
| S16-03 | Panel: registrar un producto y abrir `GET /api/v1/productos/{id}` y la tabla `productos` | Mismo id y mismos datos en la web, la API y MySQL | 30/11: id 65 con el mismo nombre, precio y categoria en el panel, en `/api/v1/productos/65` y en `productos` | OK |  |
| R13-01 | `/perfil` sin sesion | Redirige a /login | 30/11: `/perfil` en ventana privada lleva a `/login` | OK |  |
| R14-01 | `/perfil` con admin y con cliente | Muestra usuario y "Administrador" o "Cliente"; nada de claves, hashes ni cookies | 30/11: admin -> "Administrador"; cliente -> "Cliente"; sin claves, hashes ni `ROLE_` | OK |  |
| R15-01 | `GET /api/v1/productos/resumen` sin token / con token de cliente | 401 / 200 con total 53 | 30/11: 401 sin token; 200 con token de cliente: total 53 (accesorios 17, celulares 10, computadoras 1, gaming 15, laptops 10) | OK |  |
| S17-01 | `python scripts/check_local.py` | 5 lineas PASS (reglas, filtro, JS, Python/pom, compose) | 30/11: 5 PASS (reglas 9, filtro pass 6 fail 0, 9 JS, Python/pom, compose) | OK | Con Node 24 el resumen del filtro salia vacio; `check_local.py` fuerza `--test-reporter=tap` |
| S17-02 | `mvnw clean verify` | 121 pruebas, 0 fallos (incluye `ProductoRulesTest` y `HttpIntegrationTests`) | 30/11: XAMPP (MariaDB): 121 pruebas, 0 fallos. Docker (MySQL 8.4.13, puerto 3307): 121 pruebas, 0 fallos | OK | 1er intento contra Docker: `Access denied for user 'root' (using password: NO)` porque `.env` no estaba cargado en la terminal; ademas el patron de carga no aceptaba digitos (`[A-Z0-9_]`) |
| S17-03 | Tienda: buscar "audifonos" (sin tilde) | Aparecen los productos con "Audífonos" en el nombre o la descripcion | 30/11: "audifonos" y "AUDÍFONOS" encuentran el JBL Vibe Beam (la palabra esta en su descripcion) | OK |  |
| S17-04 | Tienda: iniciar sesion y revisar Almacenamiento del navegador (F12 > Aplicacion) | Token solo en Session Storage; nada en Local Storage | 30/11: `chipzone_token` solo en Session Storage de 127.0.0.1:5501; en Local Storage solo `chipzone_carrito`; en una pestaña nueva pide iniciar sesion | OK |  |
| S17-05 | `python scripts/init_env.py` (dos veces) | Crea `.env`; la segunda vez dice que ya existe y no lo cambia | 30/11: crea `.env` y `git status --short .env` no lo lista. La segunda ejecucion no se registro | Parcial |  |
| S17-06 | `docker compose -f compose.yaml -f compose.deploy.yaml up -d --build` | Contenedores `mysql` (healthy) y `app` en marcha; log "chipzone disponible" | 30/11: imagen `chipzone:local` construida (325 s); `app` en 127.0.0.1:8080 y `mysql` healthy; Flyway V1-V8 en base vacia; "chipzone disponible" y cuenta admin creada | OK | `mysql:8.4.12` no existe en Docker Hub; se cambio a `mysql:8.4`. Cortes de DNS en la descarga: se resolvio con `docker pull` por imagen y reintentos |
| S17-07 | `python scripts/smoke.py` contra Docker | `PASS: N comprobaciones`, sin OMITIDO | 30/11: `PASS: 30 comprobaciones`, sin OMITIDO (incluye tokens vencido, de otro emisor, de otra audiencia y con rol inventado) | OK |  |
| S17-08 | Crear producto en Docker, `restart app` y abrirlo | Sigue existiendo (volumen) | No se ejecuto con `restart app`; la persistencia se comprobo con `down`/`up` (S17-10) | Pendiente |  |
| S17-09 | `docker compose ... exec app id` | `uid=10001` (no root) | 30/11: `uid=10001(10001) gid=10001(10001)` | OK | Los avisos `cannot find name for user ID 10001` son esperados: el usuario no tiene nombre en la imagen |
| S17-10 | `down` y `up -d` | Los datos siguen; no se usa `down -v` | 30/11: tras `down` y `up -d --wait` siguen `admin` y la cuenta `smoke_...` en `app_users`; el log no vuelve a crear la cuenta admin | OK |  |
| R16-01 | POST de admin con un nombre ya existente | 409 y el producto original no cambia | 30/11: id 66 creado (201); mismo nombre -> 409; GET del 66 sin cambios (precio 99); DELETE 204 | OK |  |
| S17-11 | Panel en Docker (`/login` con la clave de `.env`) | 53 productos; no aparecen los cambios hechos en XAMPP | 30/11: 53 productos (1 a 53); el id 65 de XAMPP no esta | OK |  |

## Creditos
Bootstrap 5.3.8 via CDN. Imagenes de sitios de los fabricantes y tiendas (enlaces remotos).