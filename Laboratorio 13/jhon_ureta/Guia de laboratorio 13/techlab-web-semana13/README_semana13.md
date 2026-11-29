# TechLab Web

Aplicación web de cursos con Spring Boot, Spring Security, Thymeleaf, JPA, Flyway y MySQL.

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

## 2. Definir variables en la terminal

Defínalas en la misma terminal donde ejecutará la aplicación. Sin `APP_DEMO_PASSWORD`, la aplicación no inicia.

**Linux / macOS / Git Bash**

```bash
export DB_USER='techlab_app'
export DB_PASSWORD='<clave-mysql-local>'
export APP_DEMO_USERNAME='docente'
export APP_DEMO_PASSWORD='<clave-temporal-local>'
```

**Windows PowerShell**

```powershell
$env:DB_USER='techlab_app'
$env:DB_PASSWORD='<clave-mysql-local>'
$env:APP_DEMO_USERNAME='docente'
$env:APP_DEMO_PASSWORD='<clave-temporal-local>'
```

## 3. Ejecutar pruebas

Con MySQL iniciado:

```bash
./mvnw clean test
```

En Windows: `.\mvnw.cmd clean test`

## 4. Ejecutar la aplicación

```bash
./mvnw spring-boot:run
```

O bien, con el JAR:

```bash
./mvnw clean package
java -jar target/techlab-web-0.0.1-SNAPSHOT.jar
```

## 5. Usar la aplicación

- Catálogo público: <http://localhost:8080/cursos>
- Inicio de sesión: <http://localhost:8080/login>. Ingrese el usuario `APP_DEMO_USERNAME` con la clave `APP_DEMO_PASSWORD`.
- Página de sesión (requiere sesión iniciada): <http://localhost:8080/perfil>

Pruebe la API desde la terminal. Si solo indica el usuario en `-u`, curl le pedirá la clave:

```bash
curl -i http://localhost:8080/api/v1/cursos              # 401
curl -i -u docente http://localhost:8080/api/v1/cursos   # 200
```
