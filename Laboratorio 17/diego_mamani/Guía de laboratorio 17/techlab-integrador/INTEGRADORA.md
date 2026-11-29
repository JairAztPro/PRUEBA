# TechLab — guía integradora
Se conserva el proyecto acumulativo, paquete pe.edu.utp.techlab, rutas españolas, horas, usuarios persistentes y migraciones V1–V5. V6 agrega precio (los registros anteriores empiezan en cero). La API inglesa de la guía comparte CourseService; al crear por esa API se asigna una hora y al editar se conserva la duración. JWT dura 900 segundos. El emisor y formato de roles históricos se conservan. No se sustituye la autenticación persistente por cuentas en memoria.

## Windows (PowerShell, desde la raíz)
```powershell
python scripts/init-env.py
Get-Content .env | ForEach-Object { if ($_ -match '^([^=]+)=(.*)$') { [Environment]::SetEnvironmentVariable($Matches[1],$Matches[2],'Process') } }
docker compose up -d --wait mysql
.\mvnw.cmd spring-boot:run
```
Abrir http://127.0.0.1:8080/courses. Usuarios admin y user; contraseñas en .env. Si se reutiliza una BD, las cuentas existentes conservan sus contraseñas. No borrar el volumen.
En otra terminal cargar .env igual y ejecutar `python scripts/smoke.py`.

## Docker
Detener Spring antes de ejecutar `docker compose -f compose.yaml -f compose.deploy.yml up -d --build`. Para detener sin perder datos usar los mismos archivos con `down` (sin -v).

## JAR y pruebas
`./mvnw clean verify` (en Windows `.\mvnw.cmd clean verify`), luego `java -jar target/techlab.jar` con variables cargadas. Las pruebas de integración históricas requieren revisar sus perfiles y conexión MySQL; no se han ejecutado aquí. Docker empaqueta sin ejecutar las pruebas, por lo que verify debe ejecutarse antes de desplegar. `bash scripts/check-local.sh` verifica reglas y filtro sin Spring.

## Prototipo
`cd prototype` y `python -m http.server 8000 --bind 127.0.0.1`.

## Pendiente de comprobar
Arranque Java 25/Spring, Maven, MySQL, navegación, CSRF, claims negativos y despliegue. El smoke nuevo cubre CRUD y permisos API; las pruebas web y JWT históricas complementan la cobertura y pueden requerir adaptación a la nueva exigencia de login. No se afirma cumplimiento literal de la estructura inglesa ni de H2 de la guía.
