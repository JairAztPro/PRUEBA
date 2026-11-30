package pe.edu.utp.chipzone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jayway.jsonpath.JsonPath;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.utp.chipzone.security.model.Rol;
import pe.edu.utp.chipzone.security.model.UserAccount;
import pe.edu.utp.chipzone.security.repository.UserAccountRepository;

/**
 * Guía integradora, capítulo 15: prueba de integración con un servidor real (Tomcat en un puerto
 * aleatorio) y peticiones HTTP de verdad con java.net.http.HttpClient. A diferencia de MockMvc,
 * aquí pasan por la red la cadena de filtros, las cookies, los redirects y el JSON.
 * Usa bd_chipzone_test (perfil "test"). No es @Transactional: lo que crea, lo borra al final.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
@ActiveProfiles("test")
class HttpIntegrationTests {
    private static final String CLAVE = "Http-prueba-2026!";
    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @LocalServerPort private int port;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder passwords;

    private final HttpClient client = HttpClient.newHttpClient(); // no sigue redirects
    private String admin;
    private String cliente;

    private URI uri(String ruta) {
        return URI.create(ruta.startsWith("http") ? ruta : "http://127.0.0.1:" + port + ruta);
    }

    private HttpResponse<String> api(String metodo, String ruta, String token, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(uri(ruta)).header("Accept", "application/json");
        if (token != null) b.header("Authorization", "Bearer " + token);
        if (json != null) b.header("Content-Type", "application/json");
        HttpRequest.BodyPublisher cuerpo = json == null
                ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json);
        return client.send(b.method(metodo, cuerpo).build(), HttpResponse.BodyHandlers.ofString());
    }

    private String token(String usuario) throws Exception {
        HttpResponse<String> r = api("POST", "/api/v1/auth/login", null,
                "{\"username\":\"" + usuario + "\",\"password\":\"" + CLAVE + "\"}");
        assertEquals(200, r.statusCode(), r.body());
        return JsonPath.read(r.body(), "$.access_token");
    }

    @AfterEach
    void borrarCuentasDePrueba() {
        for (String u : new String[] {admin, cliente}) {
            if (u != null) users.findByUsername(u).ifPresent(users::delete);
        }
    }

    @Test
    void apiCompletaConTokensRealesSobreHttp() throws Exception {
        admin = "admin_http_" + UUID.randomUUID().toString().substring(0, 8);
        users.save(new UserAccount(admin, "Administrador", passwords.encode(CLAVE), Rol.ADMIN));
        cliente = "http_" + UUID.randomUUID().toString().substring(0, 8) + "@correo.pe";
        assertEquals(201, api("POST", "/api/v1/auth/registro", null,
                "{\"nombre\":\"Cliente HTTP\",\"correo\":\"" + cliente + "\",\"password\":\"" + CLAVE + "\"}")
                .statusCode());

        // Autenticación: sin token, token falso y clave equivocada
        assertEquals(401, api("GET", "/api/v1/productos/resumen", null, null).statusCode());
        assertEquals(401, api("GET", "/api/v1/productos/resumen", "no.es.un-token", null).statusCode());
        assertEquals(401, api("POST", "/api/v1/auth/login", null,
                "{\"username\":\"" + cliente + "\",\"password\":\"incorrecta-123\"}").statusCode());

        String lector = token(cliente);
        String editor = token(admin);
        String nombre = "HTTP " + UUID.randomUUID().toString().substring(0, 8);
        String datos = "{\"nombre\":\"" + nombre + "\",\"marca\":\"msi\",\"categoriaId\":1,\"precio\":120,\"stock\":true}";

        // Catálogo público; cliente lee pero no escribe; admin con datos malos recibe 400
        assertEquals(200, api("GET", "/api/v1/productos", null, null).statusCode());
        assertEquals(200, api("GET", "/api/v1/productos/resumen", lector, null).statusCode());
        assertEquals(403, api("POST", "/api/v1/productos", lector, datos).statusCode());
        assertEquals(400, api("POST", "/api/v1/productos", editor, "{}").statusCode());
        assertEquals(400, api("POST", "/api/v1/productos", editor,
                datos.replace("\"categoriaId\":1", "\"categoriaId\":999999")).statusCode());

        // CRUD completo con el token del admin
        HttpResponse<String> creado = api("POST", "/api/v1/productos", editor, datos);
        assertEquals(201, creado.statusCode(), creado.body());
        String location = creado.headers().firstValue("Location").orElseThrow();
        try {
            assertEquals(200, api("GET", location, null, null).statusCode());
            assertEquals(200, api("PUT", location, editor, datos.replace("120", "135")).statusCode());
            assertTrue(api("GET", location, null, null).body().contains("\"precio\":135"));
        } finally {
            assertEquals(204, api("DELETE", location, editor, null).statusCode());
        }
        assertEquals(404, api("GET", location, null, null).statusCode());
    }

    @Test
    void panelWebConCookieCsrfYLogout() throws Exception {
        admin = "admin_web_" + UUID.randomUUID().toString().substring(0, 8);
        users.save(new UserAccount(admin, "Administrador", passwords.encode(CLAVE), Rol.ADMIN));
        HttpClient navegador = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

        // Sin sesión: el panel redirige al login
        HttpResponse<String> sinSesion = navegador.send(HttpRequest.newBuilder(uri("/admin/productos")).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(302, sinSesion.statusCode());
        assertTrue(sinSesion.headers().firstValue("Location").orElse("").endsWith("/login"));

        // Login con el token CSRF del formulario
        String csrf = csrf(navegador, "/login");
        HttpResponse<String> login = postForm(navegador, "/login",
                Map.of("username", admin, "password", CLAVE, "_csrf", csrf));
        assertEquals(302, login.statusCode());
        assertTrue(login.headers().firstValue("Location").orElse("").endsWith("/admin/productos"));
        assertEquals(200, navegador.send(HttpRequest.newBuilder(uri("/admin/productos")).build(),
                HttpResponse.BodyHandlers.ofString()).statusCode());

        // Con sesión válida pero sin token CSRF: 403
        assertEquals(403, postForm(navegador, "/logout", Map.of()).statusCode());

        // Logout con CSRF: vuelve al login y el panel deja de estar disponible
        HttpResponse<String> salida = postForm(navegador, "/logout", Map.of("_csrf", csrf(navegador, "/perfil")));
        assertEquals(302, salida.statusCode());
        assertTrue(salida.headers().firstValue("Location").orElse("").endsWith("/login?logout"));
        assertEquals(302, navegador.send(HttpRequest.newBuilder(uri("/admin/productos")).build(),
                HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    private String csrf(HttpClient navegador, String ruta) throws Exception {
        String html = navegador.send(HttpRequest.newBuilder(uri(ruta)).build(),
                HttpResponse.BodyHandlers.ofString()).body();
        Matcher m = CSRF.matcher(html);
        assertTrue(m.find(), "La página no trae token CSRF: " + ruta);
        String token = m.group(1);
        assertNotNull(token);
        return token;
    }

    private HttpResponse<String> postForm(HttpClient navegador, String ruta, Map<String, String> campos)
            throws Exception {
        String cuerpo = campos.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return navegador.send(HttpRequest.newBuilder(uri(ruta))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(cuerpo)).build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
