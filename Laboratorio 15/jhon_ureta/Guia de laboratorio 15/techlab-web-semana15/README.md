# TechLab Web

Aplicación web de cursos con Spring Boot, Spring Security, Thymeleaf, JPA, Flyway y MySQL.

- **Interfaz web:** usa inicio de sesión con formulario y sesión.
- **API REST:** se protege con tokens JWT de tipo Bearer.
- **Roles:** USER puede consultar; ADMIN además gestiona los cursos.

## Requisitos

- Java 25
- Docker Desktop
- Python 3 (opcional, solo para `scripts/probar_jwt.py`)

## 1. Configurar la base de datos

Copie `.env.example` como `.env` y defina contraseñas locales:

```
DB_USER=techlab_app
DB_PASSWORD=<clave-mysql-local>
MYSQL_ROOT_PASSWORD=<clave-root-local>
```

Inicie MySQL y espere a que el estado sea `healthy`:

```bash
docker compose up -d mysql
docker compose ps
```

## 2. Ejecutar la aplicación

Defina todas las variables en la misma terminal donde ejecutará la aplicación.

Con el perfil `lab` se crean dos cuentas de laboratorio si todavía no existen:

- un administrador, con los roles USER y ADMIN;
- un estudiante, con el rol USER.

Las claves de estas cuentas deben tener entre 12 y 72 caracteres. La clave JWT se genera de forma aleatoria; si la cambia, los tokens emitidos con la clave anterior dejan de ser válidos.

**Linux / macOS / Git Bash**

```bash
export DB_USER='techlab_app'
read -r -s -p 'Clave MySQL: ' DB_PASSWORD; echo; export DB_PASSWORD
export TECHLAB_ADMIN_USER=admin
export TECHLAB_STUDENT_USER=estudiante
read -r -s -p 'Clave del administrador: ' TECHLAB_ADMIN_PASSWORD; echo; export TECHLAB_ADMIN_PASSWORD
read -r -s -p 'Clave del estudiante: ' TECHLAB_STUDENT_PASSWORD; echo; export TECHLAB_STUDENT_PASSWORD
export TECHLAB_JWT_SECRET_B64="$(openssl rand -base64 32)"
export SPRING_PROFILES_ACTIVE=lab
./mvnw spring-boot:run
```

**Windows PowerShell**

```powershell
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
.\mvnw.cmd spring-boot:run
```

Si una cuenta ya existe, cambiar estas variables no modifica su clave ni sus roles.

## 3. Usar la interfaz web

- Catálogo público: <http://localhost:8080/cursos>
- Inicio de sesión: <http://localhost:8080/login>
- Página de sesión: <http://localhost:8080/perfil>

El administrador puede crear, editar y eliminar cursos. El estudiante solo puede consultar.

## 4. Usar la API con JWT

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

| Operación | USER | ADMIN |
|---|---|---|
| `GET /api/v1/cursos`, `GET /api/v1/cursos/{id}` | Sí | Sí |
| `GET /api/v1/cursos/resumen` (total y cantidad por categoría) | Sí | Sí |
| `POST /api/v1/cursos`, `PUT /api/v1/cursos/{id}`, `DELETE /api/v1/cursos/{id}` | No (403) | Sí |

Sin token, o con un token inválido o vencido, la API responde 401.

Para probar la API sin mostrar el token, ejecute este script con la aplicación iniciada. Le pedirá el usuario y la clave:

```bash
python3 scripts/probar_jwt.py      # Windows: py scripts/probar_jwt.py
```

Ejecútelo una vez con el estudiante y otra con el administrador.

## 5. Preparar la base de pruebas (una sola vez)

Las pruebas usan una base separada, `techlab_test`. Ábrala desde el cliente de MySQL del contenedor:

```bash
docker compose exec mysql mysql -u root -p
```

```sql
CREATE DATABASE IF NOT EXISTS techlab_test
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
GRANT ALL PRIVILEGES ON techlab_test.* TO 'techlab_app'@'%';
EXIT;
```

## 6. Ejecutar pruebas

Use una terminal nueva, sin el perfil `lab`. Mantenga definidas `DB_USER` y `DB_PASSWORD`. Las pruebas usan su propia clave JWT de prueba.

**Linux / macOS**

```bash
unset SPRING_PROFILES_ACTIVE
export TECHLAB_TEST_DB_URL='jdbc:mysql://localhost:3307/techlab_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
export DB_URL="$TECHLAB_TEST_DB_URL"
./mvnw clean test
```

**Windows PowerShell**

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
$env:TECHLAB_TEST_DB_URL = 'jdbc:mysql://localhost:3307/techlab_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:DB_URL = $env:TECHLAB_TEST_DB_URL
.\mvnw.cmd clean test
```

El resultado esperado es `BUILD SUCCESS`.
