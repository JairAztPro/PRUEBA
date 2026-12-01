**Autor:** Randy Gustavo Vilcapoma Vicente

# Semana 14 — Evidencia y cierre

Se conserva el CRUD web y las migraciones originales. V4 incorpora cuentas y roles. BCrypt y JpaUserDetailsService reemplazan la identidad en memoria. API Basic stateless limitada a GET/HEAD; escrituras denegadas incluso a ADMIN. Perfil privado reutiliza el controlador anterior. MySQL conserva puerto 3307 y usuario techlab_app; publicación limitada a localhost.

## Matriz (resultados pendientes de ejecución local)
| ID | Comprobación | Esperado | Resultado real / fecha |
|---|---|---|---|
| DB1 | Flyway | V1–V4 exitosas | Pendiente |
| DB2 | Roles | USER y ADMIN según cuenta | Pendiente |
| W1 | Catálogo anónimo | 200 | Pendiente |
| W2 | Formulario anónimo | 302 login | Pendiente |
| W3 | Formulario USER | 403 | Pendiente |
| W4 | Formulario ADMIN | 200 | Pendiente |
| W5 | POST web sin CSRF | 403 | Pendiente |
| A1 | GET API sin Basic | 401 | Pendiente |
| A2 | GET API con Basic | 200 | Pendiente |
| A3 | POST API ADMIN | 403 | Pendiente |
| T1 | Suite completa | BUILD SUCCESS | Pendiente |
| P1 | Perfil anónimo / USER / ADMIN | 302 / 200 / 200 | Pendiente |

## Preguntas de cierre
1. Autenticación verifica identidad; autorización verifica permisos.
2. UserDetailsService recupera identidad y autoridades; DaoAuthenticationProvider verifica la contraseña mediante PasswordEncoder y el estado de la cuenta.
3. hasRole agrega el prefijo ROLE_ automáticamente.
4. USER recibe 403 aunque escriba directamente la ruta administrativa.
5. El navegador puede reenviar credenciales Basic automáticamente incluso sin sesión.
6. Diseñar autenticación y protección contra CSRF apropiadas, autorizar métodos y probar la frontera antes de habilitar escrituras.
7. with(user(...)) simula una identidad; no verifica MySQL ni BCrypt.

## Limitaciones de validación
El entorno de preparación tiene Java 21, no Java 25 ni Docker/Maven instalados. No se ejecutó la regresión inicial ni final ni se verificó MySQL. El ZIP original no contiene repositorio .git; crear una rama en el repositorio local si corresponde. No se inventaron resultados ni capturas.
