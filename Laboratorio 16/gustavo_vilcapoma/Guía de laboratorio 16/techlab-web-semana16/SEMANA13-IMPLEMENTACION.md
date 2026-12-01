**Autor:** Randy Gustavo Vilcapoma Vicente

# Semana 13 — Evidencia y cierre

## Matriz funcional
Los estados quedan pendientes de ejecución local. No equivalen a pruebas aprobadas.

| ID | Acción | Resultado esperado | Estado |
|---|---|---|---|
| S01 | Catálogo sin sesión | 200 | Pendiente |
| S02 | Nuevo curso sin sesión | 302 hacia login | Pendiente |
| S03 | Credenciales inválidas | Mensaje genérico | Pendiente |
| S04 | Login correcto | Catálogo y sesión válida | Pendiente |
| S05 | POST sin CSRF | 403 | Pendiente |
| S06 | Crear curso | Redirección y persistencia | Pendiente |
| S07 | Logout POST | Sesión invalidada | Pendiente |
| A01 | API sin Basic | 401 | Pendiente |
| A02 | API con Basic correcto | 200 JSON | Pendiente |
| A03 | API con clave incorrecta | 401 | Pendiente |
| T01 | clean test | BUILD SUCCESS | Pendiente |
| R01 | Perfil anónimo | 302 | Pendiente |
| R02 | Perfil autenticado | 200 y nombre | Pendiente |

## Preguntas de cierre
1. Autenticar verifica quién es el usuario; autorizar determina qué recursos puede utilizar.
2. Los filtros actúan antes de MVC para impedir que solicitudes no autorizadas lleguen al controlador.
3. La cadena API tiene un patrón más específico y debe seleccionarse antes de la cadena web general.
4. 401 indica falta de autenticación válida; 403 indica acceso prohibido, por ejemplo por CSRF; 302 redirige al navegador hacia login.
5. BCrypt genera hashes con salt y costo adaptativo, dificultando recuperar contraseñas; no almacena texto plano.
6. CSRF evita que otro sitio induzca acciones no deseadas aprovechando la sesión del navegador. Se mantiene activo en los formularios web.
7. Logout usa POST con CSRF para evitar cierres involuntarios o inducidos por enlaces externos.
8. STATELESS significa que la API no utiliza sesión HTTP para conservar la autenticación; cada solicitud presenta credenciales.
9. La cuenta en memoria no permite administración persistente de usuarios ni cambios de roles desde la base de datos.
10. En semana 14 se deberá incorporar persistencia de usuarios y roles, un UserDetailsService que consulte la base y reglas de autorización por rol.

## Reto
PerfilController, plantilla perfil.html y enlace condicional en la cabecera. Dos pruebas cubren acceso anónimo y autenticado. No se muestran datos internos ni secretos.

## Línea base y decisiones
El ZIP entregado como semana 12 contiene una carpeta y documentación de semana 11, cuatro migraciones y 21 anotaciones @Test. Se conserva el contenido acumulado sin renumerar Flyway. La suite incorpora 12 casos de seguridad adicionales (33 anotaciones @Test en total). No se pudo verificar ejecución, migraciones ni empaquetado JAR por falta de Maven y JDK 25 en el entorno. El contrato antiguo de POST API sin Content-Type se actualizó a 415 porque ahora existe un endpoint POST JSON. No se ha creado una rama Git real porque el ZIP no contiene historial; en el repositorio original ejecutar `git switch -c semana-13` antes de copiar los cambios.
