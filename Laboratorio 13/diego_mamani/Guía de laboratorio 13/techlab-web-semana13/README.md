# TechLab Web · Semana 13
Java 25 · Spring Boot 4.1.2 · Spring Security · MySQL 8.4 · Thymeleaf · Bootstrap 5.3.8.

## Ejecutar en Windows PowerShell
1. Copiar `.env.example` a `.env` y completar DB_PASSWORD y MYSQL_ROOT_PASSWORD con claves locales. Si existe un volumen previo, conservar sus credenciales originales.
2. Iniciar Docker Desktop y ejecutar:

```powershell
docker compose up -d mysql
docker compose ps
$env:DB_USER='techlab_app'
$env:DB_PASSWORD=Read-Host 'Contraseña MySQL'
$env:APP_DEMO_USERNAME='docente'
$env:APP_DEMO_PASSWORD=Read-Host 'Contraseña temporal de TechLab'
.\mvnw.cmd clean test
.\mvnw.cmd clean package
java -jar target/techlab-web-0.0.1-SNAPSHOT.jar
```

Abrir http://localhost:8080/cursos. La contraseña de TechLab es la ingresada en la terminal, no la de MySQL. En Git Bash usar `export` y `./mvnw`. MySQL utiliza puerto 3307 en el host.

## Seguridad
- Catálogo, detalle y resumen públicos; nuevo, editar, escrituras y perfil privados.
- API `/api/**`: HTTP Basic, STATELESS, sin CSRF; solo para laboratorio local, usar HTTPS fuera del equipo.
- Web: formulario, sesión, BCrypt, CSRF activo. Thymeleaf incorpora automáticamente el token en formularios POST con `th:action`, evitando duplicarlo manualmente.
- Logout POST; perfil muestra únicamente el nombre y explicación del SecurityContext.
- Se preservan V1–V4 del ZIP original, incluyendo la relación JPA con categorías.
- Las pruebas antiguas se adaptaron a las reglas nuevas; las credenciales fixture son exclusivamente de prueba.

## Verificar
```powershell
curl.exe -i http://localhost:8080/cursos
curl.exe -i http://localhost:8080/cursos/nuevo
curl.exe -i http://localhost:8080/api/v1/cursos
curl.exe -i -u docente http://localhost:8080/api/v1/cursos
```
El último comando solicita la contraseña. Repetir con una incorrecta. Consultar `SEMANA13-IMPLEMENTACION.md` para matriz y preguntas.

No se pudo ejecutar Maven en el entorno de preparación: no está instalado y el wrapper no pudo descargar su distribución. Validar localmente antes de entregar. No se adjuntan resultados ficticios.
