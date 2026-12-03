# TechLab Web — Semana 15
Java 25, Spring Boot 4.1.2, MySQL 8.4, Flyway V1–V5.

## Ejecutar en Windows PowerShell
Conservar el puerto 3307 y usuario techlab_app del proyecto original. Si ya existe el volumen, usar sus credenciales originales. No borrar volúmenes.

```powershell
$env:DB_USER='techlab_app'
$env:DB_PASSWORD=[System.Net.NetworkCredential]::new('',(Read-Host 'Clave MySQL aplicación' -AsSecureString)).Password
$env:MYSQL_ROOT_PASSWORD=[System.Net.NetworkCredential]::new('',(Read-Host 'Clave MySQL root' -AsSecureString)).Password
docker compose up -d mysql
docker compose ps
$env:TECHLAB_ADMIN_USER='admin'
$env:TECHLAB_STUDENT_USER='estudiante'
$env:TECHLAB_ADMIN_PASSWORD=[System.Net.NetworkCredential]::new('',(Read-Host 'Clave admin (12 a 72 bytes)' -AsSecureString)).Password
$env:TECHLAB_STUDENT_PASSWORD=[System.Net.NetworkCredential]::new('',(Read-Host 'Clave estudiante (12 a 72 bytes)' -AsSecureString)).Password
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:TECHLAB_JWT_SECRET_B64 = [Convert]::ToBase64String($bytes)
[Array]::Clear($bytes, 0, $bytes.Length)
$env:SPRING_PROFILES_ACTIVE='lab'
.\mvnw.cmd spring-boot:run
```
Abrir http://localhost:8080/cursos. Las cuentas se crean solo si no existen; cambiar variables no cambia claves persistidas. No usar perfil lab en producción.

## Pruebas en otra terminal
Definir DB_USER y DB_PASSWORD como arriba. Crear la base aislada:
```powershell
docker compose exec mysql mysql -u root -p
```
```sql
CREATE DATABASE IF NOT EXISTS techlab_test CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
GRANT ALL PRIVILEGES ON techlab_test.* TO 'techlab_app'@'%';
EXIT;
```
```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue
$env:TECHLAB_TEST_DB_URL='jdbc:mysql://localhost:3307/techlab_test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
$env:TECHLAB_DB_URL=$env:TECHLAB_TEST_DB_URL
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:TECHLAB_JWT_SECRET_B64 = [Convert]::ToBase64String($bytes)
[Array]::Clear($bytes, 0, $bytes.Length)

.\mvnw.cmd '-Dtest=JwtSecurityIntegrationTests' test
.\mvnw.cmd clean test
```
No ejecutar contra la base de trabajo. Las pruebas aisladas del controlador REST desactivan filtros únicamente para verificar su lógica; las pruebas de seguridad mantienen los filtros.

## Verificación manual
```sql
SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;
SELECT u.username,u.enabled,r.role FROM app_users u JOIN app_user_roles r ON r.user_id=u.id ORDER BY u.username,r.role;
```
```powershell
py scripts/probar_jwt.py
```
Ejecutar con estudiante y admin. Consultar SEMANA15-IMPLEMENTACION.md.
