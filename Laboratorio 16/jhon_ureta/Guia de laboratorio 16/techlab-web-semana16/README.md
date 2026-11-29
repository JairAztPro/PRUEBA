# TechLab Web

Aplicación web de cursos con Spring Boot, Spring Security, Thymeleaf, JPA, Flyway y MySQL.

- **Interfaz web:** usa inicio de sesión con formulario y sesión.
- **API REST:** se protege con tokens JWT de tipo Bearer.
- **Roles:** USER puede consultar; ADMIN además gestiona los cursos.

**Commit verificado:** `<pegue aquí el resultado de git rev-parse --short HEAD>`

## Requisitos

- JDK 25. Use el Maven Wrapper incluido (`./mvnw` o `.\mvnw.cmd`); no necesita instalar Maven.
- Docker Desktop, con MySQL 8.4 definido en `compose.yaml`.
- Python 3 (opcional, para `scripts/probar_jwt.py`).

Se usan dos bases de datos en el mismo servidor MySQL:

| Base | Uso |
|---|---|
| `techlab` | Ejecutar y demostrar la aplicación. |
| `techlab_test` | Solo para las pruebas automatizadas. |

## 1. Levantar MySQL

Copie `.env.example` como `.env` y defina contraseñas locales:

```
DB_USER=techlab_app
DB_PASSWORD=<clave-mysql-local>
MYSQL_ROOT_PASSWORD=<clave-root-local>
```

Luego inicie el servicio:

```bash
docker compose up -d mysql
docker compose ps mysql
```

Espere a que el estado sea `healthy`. MySQL se publica solo en `127.0.0.1:3307`.

## 2. Configuración

Estas son las variables de entorno. Sus valores no se guardan en el repositorio.

| Variable | Uso |
|---|---|
| `DB_URL` | URL JDBC. Por defecto: `jdbc:mysql://localhost:3307/techlab?serverTimezone=UTC`. |
| `DB_USER` | Usuario MySQL de la aplicación. |
| `DB_PASSWORD` | Clave del usuario MySQL. |
| `TECHLAB_JWT_SECRET_B64` | Clave aleatoria de al menos 32 bytes, en Base64, para firmar los JWT. |
| `TECHLAB_ADMIN_USER` | Nombre de la cuenta administradora. Por defecto: `admin`. |
| `TECHLAB_ADMIN_PASSWORD` | Clave del administrador (12 a 72 caracteres). |
| `TECHLAB_STUDENT_USER` | Nombre de la cuenta de estudiante. Por defecto: `estudiante`. |
| `TECHLAB_STUDENT_PASSWORD` | Clave del estudiante (12 a 72 caracteres). |
| `TECHLAB_TEST_DB_URL` | URL JDBC de `techlab_test`. Solo se usa en las pruebas. |
| `SPRING_PROFILES_ACTIVE` | Use `lab` solo para ejecutar la aplicación. |

El perfil `lab` crea las cuentas de administrador y estudiante si todavía no existen, y limita el servidor a `127.0.0.1`. No lo active al ejecutar las pruebas. Si cambia las claves de semilla después de crear las cuentas, las cuentas existentes no se modifican.

## 3. Preparar la base de pruebas (una sola vez)

Abra el cliente de MySQL del contenedor:

```bash
docker compose exec mysql mysql -u root -p
```

```sql
CREATE DATABASE IF NOT EXISTS techlab_test
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
GRANT ALL PRIVILEGES ON techlab_test.* TO 'techlab_app'@'%';
EXIT;
```

## 4. Ejecutar pruebas y construir el JAR

Use una **terminal de pruebas**, sin el perfil `lab`. Mantenga definidas `DB_USER` y `DB_PASSWORD`. Las pruebas usan su propia clave JWT.

**Linux / macOS / Git Bash**

```bash
unset SPRING_PROFILES_ACTIVE
export TECHLAB_TEST_DB_URL='jdbc:mysql://127.0.0.1:3307/techlab_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
export DB_URL="$TECHLAB_TEST_DB_URL"
./mvnw clean verify
```

**Windows PowerShell**

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
$env:TECHLAB_TEST_DB_URL = 'jdbc:mysql://127.0.0.1:3307/techlab_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:DB_URL = $env:TECHLAB_TEST_DB_URL
.\mvnw.cmd clean verify
```

El resultado esperado es `BUILD SUCCESS`. Los reportes quedan en `target/surefire-reports/` y el ejecutable en `target/techlab.jar`.

## 5. Ejecutar la aplicación

Use una **terminal de trabajo** distinta de la de pruebas, con `DB_URL` apuntando a `techlab`.

**Linux / macOS / Git Bash**

```bash
export DB_URL='jdbc:mysql://127.0.0.1:3307/techlab?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
export DB_USER='techlab_app'
read -r -s -p 'Clave MySQL: ' DB_PASSWORD; echo; export DB_PASSWORD
export TECHLAB_ADMIN_USER=admin
export TECHLAB_STUDENT_USER=estudiante
read -r -s -p 'Clave del administrador: ' TECHLAB_ADMIN_PASSWORD; echo; export TECHLAB_ADMIN_PASSWORD
read -r -s -p 'Clave del estudiante: ' TECHLAB_STUDENT_PASSWORD; echo; export TECHLAB_STUDENT_PASSWORD
export TECHLAB_JWT_SECRET_B64="$(openssl rand -base64 32)"
export SPRING_PROFILES_ACTIVE=lab
java -jar target/techlab.jar
```

**Windows PowerShell**

```powershell
$env:DB_URL = 'jdbc:mysql://127.0.0.1:3307/techlab?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:DB_USER = 'techlab_app'
$d = Read-Host 'Clave MySQL' -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $d).Password
$env:TECHLAB_ADMIN_USER = 'admin'
$env:TECHLAB_STUDENT_USER = 'estudiante'
$a = Read-Host 'Clave del administrador' -AsSecureString
$b = Read-Host 'Clave del estudiante' -AsSecureString
$env:TECHLAB_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $a).Password
$env:TECHLAB_STUDENT_PASSWORD = [System.Net.NetworkCredential]::new('', $b).Password
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes); $rng.Dispose()
$env:TECHLAB_JWT_SECRET_B64 = [Convert]::ToBase64String($bytes)
[Array]::Clear($bytes, 0, $bytes.Length)
$env:SPRING_PROFILES_ACTIVE = 'lab'
java -jar target/techlab.jar
```

Durante el desarrollo también puede usar `./mvnw spring-boot:run` en lugar del JAR.

Abra <http://127.0.0.1:8080/cursos>. Use siempre `127.0.0.1`: la sesión de `localhost` no se comparte con `127.0.0.1`.

- Catálogo público: `/cursos`
- Inicio de sesión: `/login`
- Página de sesión: `/perfil`

El administrador puede crear, editar y eliminar cursos. El estudiante solo puede consultar.

## 6. Comprobar la API REST

1. Solicite un token con usuario y clave. El token dura 10 minutos.

   ```
   POST /api/v1/auth/token
   Content-Type: application/json

   {"username": "<usuario>", "password": "<clave>"}
   ```

2. Envíe el token en cada solicitud:

   ```
   Authorization: Bearer <token>
   ```

| Operación | Sin token | USER | ADMIN |
|---|---|---|---|
| `GET /api/v1/cursos`, `GET /api/v1/cursos/{id}`, `GET /api/v1/cursos/resumen` | 401 | 200 | 200 |
| `POST /api/v1/cursos`, `PUT /api/v1/cursos/{id}`, `DELETE /api/v1/cursos/{id}` | 401 | 403 | Permitido |

Para hacer la comprobación sin mostrar el token, ejecute el script en otra terminal mientras la aplicación está en marcha:

```bash
python3 scripts/probar_jwt.py      # Windows: py scripts/probar_jwt.py
```

El script le pide el usuario, la clave y, de forma opcional, el ID de un curso para consultar su detalle. Ejecútelo una vez con el estudiante y otra con el administrador.

Para verificar en MySQL un curso registrado desde la web:

```bash
docker compose exec mysql mysql -u techlab_app -p --database=techlab
```

```sql
SELECT c.id, c.titulo, c.horas, ca.nombre AS categoria
FROM cursos c JOIN categorias ca ON ca.id = c.categoria_id
WHERE c.titulo = '<título del curso>';
```
