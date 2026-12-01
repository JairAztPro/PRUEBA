# Tienda ChipZone

Tienda online de artículos tecnológicos (Marcos de Desarrollo Web).

```
Tienda_ChipZone/
├── Backend/    Spring Boot: API REST, panel de administración y seguridad
└── Frontend/   Tienda para el cliente (HTML, CSS y JavaScript)
```

Todo se hace desde **Visual Studio Code**. XAMPP se usa aparte, solo para la base de datos.

---

## 1. Lo que necesitas (una sola vez)

| Programa | Para qué | Cómo comprobarlo |
|---|---|---|
| **JDK 21** | Ejecutar el backend | En la terminal: `echo $env:JAVA_HOME` debe mostrar la carpeta del JDK 21 |
| **XAMPP** | Base de datos MySQL | El panel de XAMPP abre y MySQL inicia |
| **Visual Studio Code** | Abrir el proyecto y las terminales | |
| Extensión **Live Server** (Ritwick Dey) | Abrir la tienda en el navegador | En VS Code: Extensiones → buscar "Live Server" → Instalar |
| **Docker Desktop** | Despliegue completo en contenedores (sección 8) | `docker version` y `docker compose version` |
| **Python 3** | Scripts `init_env.py`, `smoke.py` y `check_local.py` | `python --version` (al instalar en Windows marca "Add python.exe to PATH") |
| **Node 22+** (opcional) | Pruebas del filtro de la tienda (`check_local.py`) | `node --version` |

No hace falta instalar Maven: el proyecto trae `mvnw.cmd`.

> `mvnw.cmd` usa el JDK de `JAVA_HOME`. Si sale vacío o apunta a un JDK menor que 21, en cada terminal nueva ejecuta antes:
> `$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'` (ajusta la ruta a la carpeta de tu JDK 21).

## 2. Preparar la base de datos (XAMPP)

1. Abre XAMPP y pulsa **Start** en **Apache** y **MySQL**.
2. Entra a <http://localhost/phpmyadmin>, abre la pestaña **SQL**, pega este script y pulsa **Continuar**:

   ```sql
   DROP DATABASE IF EXISTS bd_chipzone;
   CREATE DATABASE bd_chipzone CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

   - Si **no tienes** la base `bd_chipzone`, el script solo la crea.
   - Si **ya la tienes de una versión anterior** del proyecto, el script la borra y la crea vacía.
     Hazlo así: una base vieja puede tener otras tablas o migraciones y el backend no arrancaría.
   - No crees tablas a mano. Al arrancar, el backend crea las tablas y carga los 53 productos.

La base de pruebas (`bd_chipzone_test`) se crea sola cuando ejecutas las pruebas.

## 3. Abrir el proyecto en VS Code

1. **Archivo → Abrir carpeta…** y elige la carpeta `Tienda_ChipZone` (la que contiene `Backend` y `Frontend`).
2. Abre una terminal: **Terminal → Nueva terminal**. Debe ser **PowerShell** (aparece `PS` al inicio de la línea).
3. Entra al backend:

   ```powershell
   cd Backend
   ```

   Todos los comandos `.\mvnw.cmd` se ejecutan **dentro de `Backend`**. Si ves "no se reconoce como nombre de un cmdlet",
   estás en otra carpeta: vuelve a hacer `cd Backend`.

## 4. Arrancar el backend (XAMPP)

### La primera vez: crear la cuenta del administrador

```powershell
$p = Read-Host 'Clave del administrador' -AsSecureString
$env:CHIPZONE_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $p).Password
.\mvnw.cmd spring-boot:run
```

- Al escribir la clave no se ve nada en pantalla; es normal. Debe tener **12 caracteres o más**.
- Espera hasta ver estas líneas (la primera vez tarda porque descarga dependencias):

  ```
  chipzone disponible en http://localhost:8080
  Cuenta 'admin' del panel creada con rol ADMIN.
  ```

- La cuenta queda guardada en la base. Si la creas con una clave y luego arrancas con otra, **no cambia**:
  para empezar de cero, repite el script del paso 2.

### Las siguientes veces

```powershell
.\mvnw.cmd spring-boot:run
```

Deja esta terminal abierta mientras usas el proyecto. Para detener el backend: **Ctrl + C** en esa terminal.

> Aviso esperado en el log: `CHIPZONE_JWT_SECRET_B64 no está definida`. Significa que, al reiniciar el backend,
> los clientes de la tienda deben volver a iniciar sesión. No impide nada.

## 5. Usar el proyecto

### Panel de administración

Abre <http://localhost:8080/login> e ingresa con usuario **`admin`** y la clave del paso 4.
Desde ahí se crean, editan y eliminan productos. En **Mi sesión** (<http://localhost:8080/perfil>) se ve el usuario y su rol.

### Tienda (frontend)

1. En el explorador de VS Code abre `Frontend/html/inicio.html`.
2. Clic derecho dentro del archivo → **Open with Live Server**. Se abre en `http://127.0.0.1:5501`.
3. En **Mi cuenta** crea una cuenta de cliente. Con ella puedes iniciar sesión y pagar en el carrito.

El backend debe estar encendido: la tienda toma los productos y las cuentas de él.

| Cuenta | Dónde entra | Qué puede hacer |
|---|---|---|
| Cliente (se registra en la tienda) | Tienda | Comprar. Si intenta entrar al panel, recibe "403". |
| `admin` | Panel (`/login`) | Gestionar productos. La tienda no la acepta: para comprar, crea una cuenta de cliente aparte. |

## 6. Ejecutar las pruebas

Con XAMPP encendido, abre **otra terminal** (el ícono **+** del panel de terminales) y ejecuta:

```powershell
cd Backend
.\mvnw.cmd clean verify
```

Resultado esperado: `Tests run: 121, Failures: 0, Errors: 0` y `BUILD SUCCESS`. `verify` ejecuta las pruebas y además
genera `target/chipzone.jar`. Las pruebas usan su propia base (`bd_chipzone_test`): no cambian tus productos ni tus cuentas.

**Verificación rápida sin Spring ni base de datos** (reglas de negocio, filtro de la tienda y sintaxis):

```powershell
python scripts/check_local.py
```

## 7. Probar la seguridad de la API a mano

Con el backend encendido, en otra terminal de PowerShell. Copia los bloques **en orden**.

**a) Función para ver el código de cada respuesta**

```powershell
function Probar($metodo, $url, $token) {
  $cabeceras = @{}; if ($token) { $cabeceras.Authorization = "Bearer $token" }
  $cuerpo = $null; if ($metodo -eq 'POST') {
    $cuerpo = '{"nombre":"Producto de prueba API","marca":"msi","categoriaId":1,"precio":99,"stock":true}' }
  try {
    $r = Invoke-WebRequest -Method $metodo -Uri $url -Headers $cabeceras -Body $cuerpo `
         -ContentType 'application/json' -UseBasicParsing
    "$metodo -> $($r.StatusCode)"; return $r.Content
  } catch { "$metodo -> $([int]$_.Exception.Response.StatusCode)" }
}
function Token($usuario) {
  $c = Read-Host "Clave de $usuario" -AsSecureString
  $cuerpo = @{ username = $usuario; password = [System.Net.NetworkCredential]::new('', $c).Password } | ConvertTo-Json
  (Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/v1/auth/login `
     -ContentType 'application/json' -Body $cuerpo).access_token
}
```

**b) Obtener los tokens** (cambia el correo por el de tu cuenta de cliente)

```powershell
$cliente = Token 'correo-del-cliente@gmail.com'
$admin = Token 'admin'
```

**c) Crear un producto de prueba: sin token, como cliente y como admin**

```powershell
Probar POST http://localhost:8080/api/v1/productos $null      # esperado: POST -> 401
Probar POST http://localhost:8080/api/v1/productos $cliente   # esperado: POST -> 403
$creado = Probar POST http://localhost:8080/api/v1/productos $admin
$creado                                                       # esperado: POST -> 201 y el JSON del producto
$id = ($creado[1] | ConvertFrom-Json).id
```

**d) Borrar ese mismo producto: sin token, como cliente y como admin**

```powershell
Probar DELETE "http://localhost:8080/api/v1/productos/$id" $null      # esperado: DELETE -> 401
Probar DELETE "http://localhost:8080/api/v1/productos/$id" $cliente   # esperado: DELETE -> 403
Probar DELETE "http://localhost:8080/api/v1/productos/$id" $admin     # esperado: DELETE -> 204
Probar GET "http://localhost:8080/api/v1/productos/$id" $null         # esperado: GET -> 404 (ya no existe)
```

**e) Resumen del catálogo (exige sesión)**

```powershell
Probar GET http://localhost:8080/api/v1/productos/resumen $null      # esperado: GET -> 401
Probar GET http://localhost:8080/api/v1/productos/resumen $cliente   # esperado: GET -> 200 y el total por categoría
```

Leer el catálogo (`GET /api/v1/productos`) no necesita token: la tienda es pública.
Si en el paso c) sale `POST -> 409`, el producto de prueba quedó de un intento anterior: elimínalo desde el panel y repite.
Los tokens duran 15 minutos; si sale `401` con un token que antes funcionaba, repite el paso b).

## 8. Despliegue completo con Docker

Levanta MySQL **y** la aplicación en contenedores. Requiere Docker Desktop abierto ("Engine running").
Todo en la **Terminal 1, dentro de `Backend`**. Detén antes cualquier backend que esté corriendo (Ctrl + C): usa el puerto 8080.

> La primera vez descarga cerca de 1,5 GB (imágenes de MySQL, Maven y Java, y librerías). Con internet lento puede tardar
> más de media hora. Si un comando se corta con `no such host`, `timeout` o `Host desconocido`, **repítelo**: lo ya descargado se conserva.

**a) Generar las claves (solo la primera vez).** Crea `Backend/.env`; no lo subas a Git ni lo compartas:

```powershell
python scripts/init_env.py
git status --short .env
```

El segundo comando no debe mostrar nada (Git ignora `.env`). La clave del usuario `admin` está en `.env`, línea
`CHIPZONE_ADMIN_PASSWORD` (ábrelo con Ctrl + P → `.env`; **no** es `.env.example`, que es solo la plantilla).

**b) MySQL en Docker y pruebas contra él.** Ejecuta las líneas una por una:

```powershell
docker compose up -d --wait mysql
docker compose ps
Get-Content .env | Where-Object { $_ -match '^[A-Z0-9_]+=' } | ForEach-Object { $k, $v = $_ -split '=', 2; Set-Item "env:$k" $v }
echo $env:DB_USER
$env:CHIPZONE_TEST_DB_URL = 'jdbc:mysql://127.0.0.1:3307/bd_chipzone_test?serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false'
.\mvnw.cmd clean verify
```

- `docker compose ps` debe mostrar `chipzone-mysql-1` con `(healthy)`.
- La línea `Get-Content` carga `.env` **solo en esa terminal** y no muestra nada. `echo $env:DB_USER` debe decir `chipzone_app`.
- Esperado: `Tests run: 121, Failures: 0` y `BUILD SUCCESS`.
- Después de esto, para volver a XAMPP usa **otra terminal**: esta quedó apuntando a Docker.

**c) Construir la imagen y levantar la aplicación.** Descarga primero las imágenes base (se pueden reintentar por separado):

```powershell
docker pull eclipse-temurin:21-jre
docker pull maven:3.9-eclipse-temurin-21
docker compose -f compose.yaml -f compose.deploy.yaml up -d --build
```

Comprueba, uno por uno:

```powershell
docker compose -f compose.yaml -f compose.deploy.yaml ps
docker compose -f compose.yaml -f compose.deploy.yaml logs --tail=40 app
docker compose -f compose.yaml -f compose.deploy.yaml exec app id
```

- `ps`: `chipzone-app-1` en `127.0.0.1:8080->8080/tcp` y `chipzone-mysql-1 (healthy)`.
- `logs`: Flyway aplica V1 a V8, `chipzone disponible en http://localhost:8080` y `Cuenta 'admin' del panel creada con rol ADMIN.`
- `id`: `uid=10001` (la aplicación no corre como root). Los avisos `cannot find name for user ID` son normales.

**d) Usar.** Panel: <http://localhost:8080/login> (usuario `admin`, clave de `.env`). La tienda con Live Server funciona igual
que con XAMPP. La base de Docker es **otra** base: tiene los 53 productos iniciales, no los cambios que hiciste en XAMPP.

**e) Detener y volver a levantar:**

```powershell
docker compose -f compose.yaml -f compose.deploy.yaml down
docker compose -f compose.yaml -f compose.deploy.yaml up -d --wait
```

`down` borra los contenedores pero conserva los datos (volumen `chipzone_mysql_data`). Al volver a levantar, la cuenta `admin`
y los productos siguen ahí. **No uses `down -v`**: borra la base de Docker por completo.

> Si ya habías usado `docker compose` de este proyecto antes, el volumen existente no tiene `bd_chipzone_test`.
> Para crearlo desde cero (se pierden los datos de Docker, no los de XAMPP): `docker compose down -v` y repite b).

## 9. Smoke test: comprobar la aplicación encendida

Con el backend encendido (XAMPP, JAR o Docker), en la **Terminal 2** dentro de `Backend`:

```powershell
python scripts/smoke.py            # backend en Docker (usa las claves de .env)
python scripts/smoke.py --xampp    # backend con XAMPP: pide la clave del admin
```

Comprueba en un minuto: salud, tokens (sin token, falso, vencido, de otro emisor o audiencia), permisos de cliente y admin,
validación (400), CRUD completo, nombre repetido (409), CORS de la tienda, login web con CSRF y logout.
Termina con `PASS: N comprobaciones`. Con `--xampp` pide la clave del admin sin mostrarla y omite los tokens falsificados
(el backend de XAMPP usa una clave temporal que el script no conoce). Crea y borra un producto temporal; deja una cuenta `smoke_...@chipzone.test`.

## 10. Respaldo y datos

- **Respaldo (XAMPP):** `C:\xampp\mysql\bin\mysqldump -u root bd_chipzone --result-file=respaldo_chipzone.sql`
- **Respaldo (Docker):** `docker compose exec -T mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" bd_chipzone' > respaldo_chipzone.sql`
  (en la terminal `pwsh` de VS Code; el `>` de Windows PowerShell 5 guardaría el archivo en UTF-16)
- Para restaurar, prueba primero en una base aparte. Un cambio de estructura siempre va en una migración nueva (`V9__...sql`),
  nunca editando una ya aplicada.
- `.env` y los respaldos no se suben a Git. Si una clave llegó a subirse, cámbiala: borrarla del repositorio no basta.

## 11. Problemas frecuentes

| Mensaje | Causa | Solución |
|---|---|---|
| `mvnw.cmd no se reconoce` | La terminal no está en `Backend` | `cd Backend` |
| `Communications link failure` / `Connection refused` | MySQL de XAMPP apagado | Start en MySQL (XAMPP) |
| `Unknown database 'bd_chipzone'` | Falta crear la base | Script del paso 2 |
| `Validate failed: Migrations have failed validation` | Base de una versión anterior | Script del paso 2 (la borra y la crea) |
| El log se detiene y el navegador dice "rechazó la conexión" | Hiciste clic dentro de la terminal y quedó en modo selección, que pausa el programa | Pulsa Enter o Esc en esa terminal |
| `Port 8080 was already in use` | El backend ya está corriendo en otra terminal | Ctrl + C en esa terminal, o usa la que ya está abierta |
| La tienda dice "¿Está encendido el backend?" | Backend apagado o aún arrancando | Espera la línea `chipzone disponible en http://localhost:8080` |
| No aparece `Cuenta 'admin' del panel creada` | La cuenta ya existía, o faltó definir la clave | Si no recuerdas la clave: script del paso 2 y repite el paso 4 |
| `release version 21 not supported` / `invalid target release: 21` | `JAVA_HOME` apunta a un JDK menor que 21 | Define `JAVA_HOME` (paso 1) en esa terminal |
| `python no se reconoce` | Python no está instalado o no está en el PATH | Instálalo desde python.org marcando "Add python.exe to PATH" y abre otra terminal |
| `configure DB_USER en .env` (Docker) | Falta `Backend/.env` | `python scripts/init_env.py` |
| `Access denied ... bd_chipzone_test` (Docker) | El volumen de MySQL se creó antes de este cambio | `docker compose down -v` y repite la sección 8 b) |
| `smoke.py`: `No se pudo conectar` | El backend no está encendido | Arráncalo y espera `chipzone disponible` |
| `Access denied for user 'root'@'172.18.0.1' (using password: NO)` | Las pruebas contra Docker se ejecutaron sin cargar `.env` en esa terminal | Ejecuta la línea `Get-Content .env ...` de la sección 8 b) y comprueba `echo $env:DB_USER` |
| `no such host`, `timeout awaiting response headers`, `Host desconocido` | Se cortó internet o el DNS durante una descarga | Repite el mismo comando. En Maven agrega `-U`: `.\mvnw.cmd -U clean verify` |
| `failed to resolve reference "docker.io/library/mysql:..."` | Versión de imagen inexistente en `compose.yaml` | Debe decir `image: mysql:8.4` |
| No puedes entrar con la clave de `.env.example` | Ese archivo es solo la plantilla | Usa la clave de `Backend/.env` |
| Consola del navegador: `Tracking Prevention blocked access to storage` | Edge bloquea el almacenamiento a librerías de otros dominios (CDN) | No afecta a la tienda; se puede ignorar |

Detalles técnicos (rutas, migraciones, variables y matriz de pruebas): `Backend/README.md`.
