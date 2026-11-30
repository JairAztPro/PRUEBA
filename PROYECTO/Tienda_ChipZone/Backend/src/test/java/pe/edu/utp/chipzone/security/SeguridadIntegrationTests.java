package pe.edu.utp.chipzone.security;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.chipzone.security.model.Rol;
import pe.edu.utp.chipzone.security.model.UserAccount;
import pe.edu.utp.chipzone.security.repository.UserAccountRepository;

/**
 * Aplicación completa contra bd_chipzone_test: Flyway (V8), JpaUserDetailsService, BCrypt y JWT.
 * {@code @Transactional} revierte cada prueba, así que las cuentas creadas no quedan guardadas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SeguridadIntegrationTests {
    private static final String CLAVE = "Solo-prueba-2026!";
    private static final String PRODUCTO = """
        {"nombre":"Producto de prueba %s","marca":"msi","categoriaId":1,"precio":99,"stock":true}
        """;

    @Autowired private MockMvc mvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder passwords;

    private static String correoUnico() {
        return "cliente_" + UUID.randomUUID().toString().substring(0, 8) + "@correo.pe";
    }

    private String registrar(String correo) throws Exception {
        String body = "{\"nombre\":\"Ana Torres\",\"correo\":\"" + correo + "\",\"password\":\"" + CLAVE + "\"}";
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roles[0]").value("CLIENTE"));
        return correo;
    }

    private String bearer(String usuario) throws Exception {
        MvcResult r = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + usuario + "\",\"password\":\"" + CLAVE + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token_type").value("Bearer"))
                .andExpect(jsonPath("$.expires_in").value(7200))
                .andReturn();
        return "Bearer " + JsonPath.read(r.getResponse().getContentAsString(), "$.access_token");
    }

    private String crearAdmin() {
        String nombre = "admin_" + UUID.randomUUID().toString().substring(0, 8);
        users.saveAndFlush(new UserAccount(nombre, "Administrador", passwords.encode(CLAVE), Rol.ADMIN));
        return nombre;
    }

    @Test
    void elRegistroCreaUnClienteConClaveCifrada() throws Exception {
        String correo = registrar(correoUnico());

        UserAccount cuenta = users.findByUsername(correo).orElseThrow();
        assertEquals(Set.of("ROLE_CLIENTE"), cuenta.getRoles());
        assertTrue(cuenta.getPasswordHash().startsWith("$2"), "Se guarda un hash BCrypt");
        assertNotEquals(CLAVE, cuenta.getPasswordHash());
    }

    @Test
    void correoRepetidoDevuelve409AunqueCambienMayusculas() throws Exception {
        String correo = registrar(correoUnico());
        String body = "{\"nombre\":\"Otra\",\"correo\":\"" + correo.toUpperCase() + "\",\"password\":\"" + CLAVE + "\"}";
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void loginFallidoNoRevelaSiElCorreoExiste() throws Exception {
        String correo = registrar(correoUnico());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + correo + "\",\"password\":\"incorrecta-123\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nadie@correo.pe\",\"password\":\"incorrecta-123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elClienteVeSuCuentaPeroNoPuedeCrearProductos() throws Exception {
        String correo = registrar(correoUnico());
        String token = bearer(correo);

        mvc.perform(get("/api/v1/auth/yo").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value(correo))
                .andExpect(jsonPath("$.nombre").value("Ana Torres"))
                .andExpect(jsonPath("$.roles[0]").value("CLIENTE"));

        mvc.perform(post("/api/v1/productos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO.formatted("cliente")))
                .andExpect(status().isForbidden());
    }

    @Test
    void elAdminCreaProductosConSuToken() throws Exception {
        String token = bearer(crearAdmin());
        mvc.perform(post("/api/v1/productos").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUCTO.formatted(UUID.randomUUID().toString().substring(0, 6))))
                .andExpect(status().isCreated());
    }

    @Test
    void panelConFormularioSoloParaAdmin() throws Exception {
        String admin = crearAdmin();
        MvcResult sesionAdmin = mvc.perform(formLogin("/login").user(admin).password(CLAVE))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(redirectedUrl("/admin/productos"))
                .andReturn();
        mvc.perform(get("/admin/productos")
                        .session((MockHttpSession) sesionAdmin.getRequest().getSession(false)))
                .andExpect(status().isOk());

        String correo = registrar(correoUnico());
        MvcResult sesionCliente = mvc.perform(formLogin("/login").user(correo).password(CLAVE))
                .andExpect(authenticated().withRoles("CLIENTE"))
                .andReturn();
        mvc.perform(get("/admin/productos")
                        .session((MockHttpSession) sesionCliente.getRequest().getSession(false)))
                .andExpect(status().isForbidden());

        mvc.perform(formLogin("/login").user(admin).password("clave-equivocada"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    // ---- Semana 16: integración de punta a punta con tokens reales emitidos por HTTP ----

    private static String productoJson(String nombre, int precio) {
        return "{\"nombre\":\"" + nombre + "\",\"marca\":\"msi\",\"categoriaId\":1,\"precio\":"
                + precio + ",\"stock\":true}";
    }

    private static String nombreUnico() {
        return "ChipZone S16 " + UUID.randomUUID().toString().substring(0, 8);
    }

    /** Crea un producto con el token de admin y devuelve su id. */
    private Number crearConAdmin(String admin, String nombre, int precio) throws Exception {
        MvcResult creado = mvc.perform(post("/api/v1/productos").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson(nombre, precio)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
    }

    @Test
    void cambioEnApiSeReflejaEnWebYRespetaRoles() throws Exception {
        String base = "/api/v1/productos";
        String admin = crearAdmin();
        String editor = bearer(admin);
        String lector = bearer(registrar(correoUnico()));
        String nombre = nombreUnico();

        // El cliente envía datos válidos: el 403 indica falta de permiso, no un error de datos
        mvc.perform(post(base).header("Authorization", lector)
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson(nombre, 150)))
                .andExpect(status().isForbidden());

        MvcResult creado = mvc.perform(post(base).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson(nombre, 150)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.categoriaId").value(1))
                .andReturn();
        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String api = base + "/" + id;
        String location = creado.getResponse().getHeader("Location");
        assertNotNull(location, "Falta Location en la respuesta 201");
        assertTrue(location.endsWith(api), "Location no apunta al producto creado");

        // El mismo id se lee en la API (catálogo público) y en el panel web del administrador
        mvc.perform(get(api))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(jsonPath("$.precio").value(150));
        mvc.perform(get("/admin/productos/" + id).with(user(admin).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(nombre)));

        // Editar: 403 para el cliente, 200 para el admin, y el cambio se ve en la web
        mvc.perform(put(api).header("Authorization", lector)
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson(nombre, 175)))
                .andExpect(status().isForbidden());
        mvc.perform(put(api).header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON).content(productoJson(nombre, 175)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(175));
        mvc.perform(get("/admin/productos/" + id).with(user(admin).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("175")));

        // Eliminar: 403 para el cliente, 204 para el admin y luego 404 en API y web
        mvc.perform(delete(api).header("Authorization", lector))
                .andExpect(status().isForbidden());
        mvc.perform(delete(api).header("Authorization", editor))
                .andExpect(status().isNoContent());
        mvc.perform(get(api))
                .andExpect(status().isNotFound());
        mvc.perform(get("/admin/productos/" + id).with(user(admin).roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminConCuerpoVacioRecibe400PorValidacion() throws Exception {
        // Supera la autorización (token ADMIN real) y falla después, en la validación del cuerpo
        mvc.perform(post("/api/v1/productos").header("Authorization", bearer(crearAdmin()))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nombre").isArray())
                .andExpect(jsonPath("$.errors.precio").isArray());
    }

    @Test
    void nombreDuplicadoDevuelve409YNoAlteraElOriginal() throws Exception {
        // Reto de consolidación de la semana 16
        String editor = bearer(crearAdmin());
        String nombre = nombreUnico();
        Number id = crearConAdmin(editor, nombre, 210);

        mvc.perform(post("/api/v1/productos").header("Authorization", editor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoJson(nombre.toUpperCase(), 999)))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/v1/productos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value(nombre))
                .andExpect(jsonPath("$.precio").value(210));
    }

    @Test
    void resumenConTokenRealCuadraConElCatalogo() throws Exception {
        // Reto de la semana 15 contra la base real de pruebas (53 productos de las migraciones)
        String token = bearer(registrar(correoUnico()));
        mvc.perform(get("/api/v1/productos/resumen"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/productos/resumen").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(53))
                .andExpect(jsonPath("$.porCategoria[?(@.categoria == 'gaming')].cantidad").value(15))
                .andExpect(jsonPath("$.porCategoria[?(@.categoria == 'accesorios')].cantidad").value(17));
    }
}
