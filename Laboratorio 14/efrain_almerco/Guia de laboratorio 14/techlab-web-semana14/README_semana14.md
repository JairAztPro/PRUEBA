# TechLab Web

Aplicación web de cursos con Spring Boot, Spring Security, Thymeleaf, JPA, Flyway y MySQL. Los usuarios se guardan en MySQL con dos roles: USER (consulta) y ADMIN (gestión de cursos).

## Requisitos

- Java 25
- Docker Desktop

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

## 2. Ejecutar la aplicación con las cuentas de laboratorio

El perfil `lab` crea dos cuentas si todavía no existen:

- un administrador, con los roles USER y ADMIN;
- un estudiante, con el rol USER.

Las claves deben tener entre 12 y 72 caracteres.

**Linux / macOS**

```bash
export DB_USER='techlab_app'
read -r -s -p 'Clave MySQL: ' DB_PASSWORD; echo; export DB_PASSWORD
export TECHLAB_ADMIN_USER=admin
export TECHLAB_STUDENT_USER=estudiante
read -r -s -p 'Clave del administrador: ' TECHLAB_ADMIN_PASSWORD; echo; export TECHLAB_ADMIN_PASSWORD
read -r -s -p 'Clave del estudiante: ' TECHLAB_STUDENT_PASSWORD; echo; export TECHLAB_STUDENT_PASSWORD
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
$env:SPRING_PROFILES_ACTIVE = 'lab'
.\mvnw.cmd spring-boot:run
```

Si una cuenta ya existe, cambiar estas variables no modifica su clave ni sus roles.

## 3. Usar la aplicación

- Catálogo público: <http://localhost:8080/cursos>
- Inicio de sesión: <http://localhost:8080/login>
- Página de sesión: <http://localhost:8080/perfil>

Qué puede hacer cada rol:

- **Administrador:** crear, editar y eliminar cursos.
- **Estudiante:** solo consultar el catálogo.

Pruebe la API desde la terminal. Si solo indica el usuario en `-u`, curl le pedirá la clave:

```bash
curl -i http://localhost:8080/api/v1/cursos                                    # 401
curl -i -u "$TECHLAB_STUDENT_USER" http://localhost:8080/api/v1/cursos         # 200
curl -i -u "$TECHLAB_ADMIN_USER" -X POST http://localhost:8080/api/v1/cursos   # 403 (la API es de solo lectura)
```

Para revisar los usuarios y sus roles en MySQL:

```sql
SELECT u.username, u.enabled, r.role
FROM app_users u JOIN app_user_roles r ON r.user_id = u.id
ORDER BY u.username, r.role;
```

## 4. Preparar la base de pruebas (una sola vez)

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

## 5. Ejecutar pruebas

Use una terminal nueva, sin el perfil `lab`. Mantenga definidas `DB_USER` y `DB_PASSWORD`.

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
