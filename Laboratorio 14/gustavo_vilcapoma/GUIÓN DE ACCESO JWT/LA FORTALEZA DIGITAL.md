**Autor:** Randy Gustavo Vilcapoma Vicente

### 🎭 La fortaleza digital: El pase de acceso JWT

Duración: 7–9 minutos Participantes: 3 personas Tema: Integración de JWT con Spring Security en Spring Boot.

### Reparto

* Persona 1 — Empleado: Representa al usuario que intenta acceder a la aplicación.

* Persona 2 — Jefe de Seguridad: Representa Spring Security y sus mecanismos de autenticación y autorización.

* Persona 3 — Encargado de Credenciales / Intruso: Representa al servidor que emite los JWT y posteriormente interpreta al intruso.

### Escena 1 — Un edificio que guarda secretos

El empleado se aproxima a la entrada de un edificio. El jefe de seguridad le bloquea el paso.

Persona 1 (Empleado):

— Buenos días. Vengo a trabajar. Necesito entrar al edificio.

Persona 2 (Jefe de Seguridad):

— ¡Alto! Este edificio contiene información confidencial. No podemos permitir que cualquiera entre.

Persona 1 (Empleado):

— ¡Pero trabajo aquí! ¿Acaso tengo que demostrarlo cada vez que entro a una oficina?

Persona 2 (Jefe de Seguridad):

— No necesariamente. Primero debemos comprobar tu identidad. Después recibirás un pase que podrás presentar en las áreas autorizadas.

Persona 3 (Encargado):

— Bienvenido a nuestra fortaleza digital. Aquí, el edificio representa una aplicación web, nuestro jefe de seguridad representa Spring Security y el pase de acceso representa un JSON Web Token, conocido como JWT.

### Escena 2 — La oficina de identificación

El empleado entrega sus credenciales al encargado.

Persona 1 (Empleado):

— Aquí están mi usuario y contraseña. ¿Ya puedo pasar?

Persona 3 (Encargado):

— Primero debemos comprobar que realmente perteneces a esta empresa.

Persona 2 (Jefe de Seguridad):

— ¡Activando el proceso de autenticación! AuthenticationManager coordina la verificación de tus credenciales mediante los componentes configurados.

Persona 3 (Encargado):

— ¡Identidad confirmada! Ahora te entregaré un pase digital firmado.

Persona 1 (Empleado):

— ¿Y qué tiene de especial ese pase?

Persona 3 (Encargado, mostrando una tarjeta):

— Tiene tres elementos fundamentales.

HEADER

Tipo y algoritmo

PAYLOAD

Identidad, permisos y vencimiento

SIGNATURE

Firma criptográfica

Las tres partes de un JWT firmado: Header.Payload.Signature

Persona 2 (Jefe de Seguridad):

— El sello permite detectar si alguien altera el contenido del pase. Y recuerda: el pase tiene una fecha de vencimiento.

Persona 1 (Empleado):

— ¡Perfecto! Entonces no tengo que volver a dar mi contraseña en cada puerta.

### Escena 3 — Los controles de acceso

El empleado se dirige hacia una oficina restringida.

Persona 1 (Empleado):

— Necesito entrar al departamento de inventario. Aquí está mi pase.

Persona 2 (Jefe de Seguridad, inspeccionándolo):

— Revisaremos su firma, su vigencia y las demás condiciones de seguridad.

Persona 3 (Encargado):

— En Spring Security, esta revisión puede realizarse mediante el mecanismo Bearer Token de OAuth2 Resource Server o un filtro JWT personalizado.

Persona 2 (Jefe de Seguridad):

— ¡Pase válido! Ahora registraré tu identidad y autoridades en el SecurityContext durante esta solicitud.

Persona 1 (Empleado):

— Entonces, ¿ya puedo entrar a cualquier oficina?

Persona 2 (Jefe de Seguridad, golpeando la mesa):

— ¡NEGATIVO! Que seas empleado no significa que seas director de la empresa.

Persona 3 (Encargado):

— Esa es la diferencia entre autenticación y autorización. La primera confirma quién eres. La segunda determina a qué recursos puedes acceder.

Persona 2 (Jefe de Seguridad):

— Tienes permiso para consultar inventario. ¡Acceso concedido!

### Escena 4 — El pase falsificado

El empleado se retira. La Persona 3 cambia de personaje y actúa como un intruso.

Persona 3 (Intruso):

— ¡Ja, ja, ja! Conseguí un pase de empleado. ¡Cambiaré el cargo de USER a ADMIN y entraré a la oficina del director!

Persona 2 (Jefe de Seguridad):

— ¡DETENTE! Muéstrame tu credencial.

Persona 3 (Intruso):

— ¡Aquí está! Como puedes ver, ahora soy administrador.

Persona 2 (Jefe de Seguridad, dramáticamente):

— ¡FALSIFICACIÓN DETECTADA! El contenido fue modificado, pero el sello criptográfico ya no coincide.

Persona 3 (Intruso):

— ¡¿Cómo es posible?! ¡Si cambié mis permisos!

Persona 2 (Jefe de Seguridad):

— Puedes escribir lo que quieras en el pase, pero no puedes producir una firma válida sin la clave correspondiente.

Persona 1 (Empleado, como narrador):

— La firma del JWT permite detectar alteraciones. Sin embargo, si alguien roba un pase auténtico todavía vigente, podría utilizarlo. Por eso es importante proteger los tokens, utilizar HTTPS y establecer tiempos de expiración adecuados.

### Escena 5 — ¿Dónde entra Spring Boot?

Los tres personajes se colocan frente al público para explicar la analogía técnicamente.

Persona 1 (Empleado):

— Ahora entiendo cómo funciona el edificio, pero ¿cómo se implementa este sistema en una aplicación web?

Persona 2 (Jefe de Seguridad):

— En Spring Boot configuramos SecurityFilterChain, que establece las reglas de seguridad y los mecanismos de autenticación.

Persona 3 (Encargado):

— Cuando el usuario inicia sesión correctamente, el servidor genera un JWT firmado. El cliente lo conserva y lo envía en las siguientes solicitudes protegidas.

```http
GET /api/inventario
Authorization: Bearer <jwt>
```

Persona 2 (Jefe de Seguridad):

— Spring Security valida el token, establece la autenticación en el SecurityContext y comprueba si el usuario tiene autorización para acceder al recurso solicitado.

### Del edificio a Spring Security

| Analogía teatral               | Implementación técnica         |
| ------------------------------ | ------------------------------ |
| Empleado presenta credenciales | Login + AuthenticationManager  |
| Oficina emite el pase          | Servidor genera JWT firmado    |
| Empleado muestra el pase       | Authorization: Bearer JWT      |
| Guardia verifica el pase       | Filtro JWT / Resource Server   |
| Guardia consulta permisos      | SecurityContext + autorización |
| Empleado entra a su oficina    | Acceso al controlador REST     |

### Escena 6 — El cierre dramático

Persona 1 (Empleado):

— ¡Ahora lo comprendo! No necesito presentar mi contraseña cada vez que solicito un recurso. Solo debo mostrar mi pase digital.

Persona 3 (Encargado):

— Y ese pase contiene información firmada que permite comprobar su integridad y su vigencia.

Persona 2 (Jefe de Seguridad):

— Pero recuerda: ¡tener un pase válido no significa tener acceso ilimitado!

Persona 1 (Empleado):

— Porque JWT permite demostrar mi identidad...

Persona 3 (Encargado):

— ¡Y Spring Security verifica la autenticación y aplica las reglas de autorización!

Personas 1, 2 y 3 (Todos juntos):

> ¡JWT es el pase, Spring Security es el sistema de vigilancia y nuestra aplicación web es la fortaleza que debemos proteger!

