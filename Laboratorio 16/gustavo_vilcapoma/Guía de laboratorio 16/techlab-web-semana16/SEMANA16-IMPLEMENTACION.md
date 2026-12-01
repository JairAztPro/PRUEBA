**Autor:** Randy Gustavo Vilcapoma Vicente

# Semana 16 — Integración TechLab

## Arquitectura
CourseViewController y CourseController comparten CourseService, que aplica unicidad del título y existencia de categoría. Si REST guarda pero web no muestra el curso, revisar primero el ID y la respuesta del controlador MVC, su modelo y plantilla; después confirmar que ambos usan el mismo servicio y esquema. HTML orienta, Bean Validation valida campos, el servicio aplica reglas y MySQL protege integridad. La web usa sesión y CSRF; REST usa JWT y roles.

## Diferencias respecto de la guía
El proyecto recibido publica MySQL en 127.0.0.1:3307 y tiene cinco migraciones: V3 añade categoría textual, V4 crea la relación y V5 usuarios/roles. Se conservan sin cambios para evitar errores de checksum. Categoría 2 = Back-end. Compose usa los nombres DB_USER, DB_PASSWORD y MYSQL_ROOT_PASSWORD existentes. El perfil lab escucha en 127.0.0.1:8080.

## Demostración
1. Ejecutar el entorno del README. Consultar migraciones con `scripts/verificar_semana16.sql` (cliente MySQL, esquema techlab).
2. Sin sesión, abrir /cursos (200) y /cursos/nuevo (302 a login). Entrar como estudiante y abrir /cursos/nuevo (403).
3. Entrar como admin, crear TechLab S16 01, 24 horas, Back-end. Guardar ID del detalle. Repetir título: debe mostrar error sin duplicar. Si ya existe, elegir otro sufijo y ajustar SQL.
4. DevTools a 360 px: recorrer formulario con Tab, comprobar foco, etiquetas, errores y ausencia de desbordamiento.
5. Consultar SQL y ejecutar `py scripts/probar_jwt.py` como estudiante y admin con el mismo ID. Comparar los cuatro campos. No capturar credenciales ni tokens.
6. En terminal separada ejecutar clean verify sobre techlab_test. Revisar target/surefire-reports, incluyendo JwtSecurityIntegrationTests. Arrancar JAR sobre techlab, repetir detalle y API, verificar roles y persistencia.

## Pruebas añadidas
- cambioEnApiSeReflejaEnWebYRespetaRoles: JWT de ADMIN obtenido por HTTP, USER 403, creación 201 y Location, lectura REST y MVC, actualización 200 visible en web, eliminación 204 y consulta 404.
- tituloDuplicadoDevuelve409YConservaOriginal: el 409 verifica una regla de negocio con identidad autorizada y cuerpo válido, a diferencia del 400 (validación de campos) y 403 (autorización). El GET comprueba que no se sobrescribieron los datos.

## Estado
Código implementado; ejecución de Maven, MySQL, navegador y JAR pendiente en entorno con JDK 25 y Docker. No se incluyen resultados simulados ni JAR sin verificar. La matriz identifica evidencias pendientes.
