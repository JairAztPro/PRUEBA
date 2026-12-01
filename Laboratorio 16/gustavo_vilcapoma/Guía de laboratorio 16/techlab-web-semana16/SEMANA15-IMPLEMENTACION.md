**Autor:** Randy Gustavo Vilcapoma Vicente

# Semana 15 — Seguridad JWT

Se conserva la web por sesión y CSRF; la API acepta únicamente Bearer HS256, con duración de 600 segundos, emisor, audiencia, sujeto, roles y tiempos validados. El endpoint POST /api/v1/auth/token recibe JSON y devuelve no-store. El reto GET /api/v1/cursos/resumen devuelve totalCursos y porCategoria (incluye categorías vacías).

## Corrección necesaria del proyecto recibido
El ZIP contenía dos migraciones V4: relación cursos/categorías y usuarios/roles. Flyway no admite versiones duplicadas. Se conserva V4 de categorías y se renombra exclusivamente el archivo de usuarios a V5, sin modificar su SQL. Si una base ya registró V4 de usuarios, no ejecutar automáticamente: revisar su historial y planificar una migración compatible. No borrar datos ni ejecutar repair a ciegas.

## Matriz de evidencias
Resultados pendientes de ejecución local: el entorno de preparación no dispone de Java 25, Maven instalado ni Docker. No se afirma BUILD SUCCESS.

| ID | Caso | Esperado | Resultado real / fecha |
|---|---|---|---|
| T1 | Credenciales válidas | 200 no-store | Pendiente |
| T2 | Credenciales incorrectas o cuenta deshabilitada | 401 | Pendiente |
| A1 | GET sin token | 401 | Pendiente |
| A2 | GET USER | 200 | Pendiente |
| A3 | POST USER | 403 | Pendiente |
| A4 | POST ADMIN vacío | 400 | Pendiente |
| A5 | Firma, iss o aud incorrectos | 401 | Pendiente |
| A6 | Token vencido | 401 | Pendiente |
| W1 | Web privada sin sesión | 302 | Pendiente |
| W2 | POST web sin CSRF | 403 | Pendiente |
| R1 | Suite completa | BUILD SUCCESS | Pendiente |

## Preguntas de cierre
1. El JWT firmado no cifra su contenido; los claims pueden leerse.
2. La firma verifica integridad y procedencia; iss identifica emisor, aud destinatario y exp vencimiento.
3. La sesión mantiene contexto en servidor y usa cookie; Bearer se valida en cada solicitud API.
4. La autorización no garantiza que el cuerpo cumpla Bean Validation.
5. El JWT puede seguir vigente hasta expirar; la revocación inmediata requiere mecanismos adicionales.
6. Reevaluar CSRF si se usan cookies u otras credenciales enviadas automáticamente por el navegador.
7. with(jwt()) simula autenticación; un JWT firmado pasa por el decoder real y sus validadores.
