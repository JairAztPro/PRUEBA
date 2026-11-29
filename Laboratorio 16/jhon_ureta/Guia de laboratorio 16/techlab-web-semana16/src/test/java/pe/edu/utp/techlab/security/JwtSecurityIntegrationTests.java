package pe.edu.utp.techlab.security;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.crypto.spec.SecretKeySpec;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlab.security.model.UserAccount;
import pe.edu.utp.techlab.security.repository.UserAccountRepository;
import pe.edu.utp.techlab.security.service.TokenService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.url=${TECHLAB_TEST_DB_URL}",
    "app.jwt.secret-base64=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
    "app.jwt.issuer=https://techlab.local",
    "app.jwt.audience=techlab-api"
})
@Transactional
class JwtSecurityIntegrationTests {
    private static final String PASSWORD = "Solo-prueba-15!";
    private static final String ISSUER = "https://techlab.local";
    private static final String AUDIENCE = "techlab-api";
    @Autowired private MockMvc mvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder passwords;
    @Autowired private TokenService tokens;
    @Autowired private JwtEncoder encoder;
    private String admin;
    private String student;

    @BeforeEach
    void prepare() {
        String id = UUID.randomUUID().toString().replace("-", "");
        admin = "admin_" + id;
        student = "student_" + id;
        users.save(new UserAccount(admin, passwords.encode(PASSWORD), true,
            Set.of("ROLE_USER", "ROLE_ADMIN")));
        users.save(new UserAccount(student, passwords.encode(PASSWORD), true,
            Set.of("ROLE_USER")));
        users.flush();
    }

    private String bearer(String username) {
        return "Bearer " + tokens.issue(username, PASSWORD).access_token();
    }

    private String sign(JwtEncoder signer, String issuer, String audience,
                        Instant issued, Instant expires) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer)
            .subject(student).audience(List.of(audience))
            .issuedAt(issued).expiresAt(expires)
            .claim("roles", List.of("ROLE_USER")).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
            .type("JWT").build();
        return "Bearer " + signer.encode(
            JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private String signWithoutExpiry(Instant issued) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(ISSUER)
            .subject(student).audience(List.of(AUDIENCE)).issuedAt(issued)
            .claim("roles", List.of("ROLE_USER")).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
            .type("JWT").build();
        return "Bearer " + encoder.encode(
            JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Test
    void credentialsIssueARealTokenWithoutCaching() throws Exception {
        String body = "{\"username\":\"" + student
            + "\",\"password\":\"" + PASSWORD + "\"}";
        mvc.perform(post("/api/v1/auth/token")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", containsString("no-store")))
            .andExpect(jsonPath("$.access_token").isString())
            .andExpect(jsonPath("$.token_type").value("Bearer"))
            .andExpect(jsonPath("$.expires_in").value(600));
        String invalid = "{\"username\":\"" + student
            + "\",\"password\":\"incorrecta\"}";
        mvc.perform(post("/api/v1/auth/token")
                .contentType(MediaType.APPLICATION_JSON).content(invalid))
            .andExpect(status().isUnauthorized());
        String disabled = "off_" + UUID.randomUUID().toString().replace("-", "");
        users.saveAndFlush(new UserAccount(disabled, passwords.encode(PASSWORD),
            false, Set.of("ROLE_USER")));
        String disabledBody = "{\"username\":\"" + disabled
            + "\",\"password\":\"" + PASSWORD + "\"}";
        mvc.perform(post("/api/v1/auth/token")
                .contentType(MediaType.APPLICATION_JSON).content(disabledBody))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void bearerAndRolesProtectTheApi() throws Exception {
        mvc.perform(get("/api/v1/cursos"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/cursos").with(httpBasic(student, PASSWORD)))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/cursos")
                .header("Authorization", bearer(student)))
            .andExpect(status().isOk());
        mvc.perform(post("/api/v1/cursos")
                .header("Authorization", bearer(student))
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/cursos")
                .header("Authorization", bearer(admin))
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsExpiredWrongAudienceIssuerAndSignature() throws Exception {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        String expired = sign(encoder, ISSUER, AUDIENCE,
            now.minusSeconds(600), now.minusSeconds(300));
        String wrongAud = sign(encoder, ISSUER, "otro-servicio",
            now, now.plusSeconds(600));
        String wrongIss = sign(encoder, "https://otro.local", AUDIENCE,
            now, now.plusSeconds(600));
        JwtEncoder attacker = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec(new byte[32], "HmacSHA256"))
            .algorithm(MacAlgorithm.HS256).build();
        String wrongKey = sign(attacker, ISSUER, AUDIENCE,
            now, now.plusSeconds(600));
        String missingExp = signWithoutExpiry(now);
        for (String invalid : List.of(expired, wrongAud, wrongIss,
                wrongKey, missingExp)) {
            mvc.perform(get("/api/v1/cursos")
                    .header("Authorization", invalid))
                .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void webSessionRulesRemainIndependent() throws Exception {
        mvc.perform(get("/cursos")).andExpect(status().isOk());
        mvc.perform(get("/cursos/nuevo"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/cursos").with(user(admin).roles("ADMIN")))
            .andExpect(status().isForbidden());
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/login")
                .with(csrf()).param("username", admin)
                .param("password", PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andReturn().getRequest().getSession(false);
        org.junit.jupiter.api.Assertions.assertNotNull(session);
        mvc.perform(get("/api/v1/cursos").session(session))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void summaryRequiresValidBearer() throws Exception {
        mvc.perform(get("/api/v1/cursos/resumen"))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/cursos/resumen")
                .header("Authorization", bearer(student)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalCursos").isNumber())
            .andExpect(jsonPath("$.porCategoria").isArray());
        mvc.perform(get("/api/v1/cursos/resumen")
                .header("Authorization", bearer(admin)))
            .andExpect(status().isOk());
    }

    private String bearerAdminDesdeHttp() throws Exception {
        String body = """
            {"username":"%s","password":"%s"}
            """.formatted(admin, PASSWORD);
        MvcResult login = mvc.perform(post("/api/v1/auth/token")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.access_token").isString())
            .andReturn();
        String jwt = JsonPath.read(login.getResponse().getContentAsString(),
            "$.access_token");
        return "Bearer " + jwt;
    }

    private String cursoJson(String titulo, int horas) {
        return """
            {"titulo":"%s","horas":%d,"categoriaId":2}
            """.formatted(titulo, horas);
    }

    @Test
    void cambioEnApiSeReflejaEnWebYRespetaRoles() throws Exception {
        String base = "/api/v1/cursos";
        String editor = bearerAdminDesdeHttp();
        String lector = bearer(student);
        String titulo = "TechLab S16 " + UUID.randomUUID();

        mvc.perform(post(base).header("Authorization", lector)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cursoJson(titulo, 24)))
            .andExpect(status().isForbidden());

        MvcResult creado = mvc.perform(post(base).header("Authorization", editor)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cursoJson(titulo, 24)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.categoriaId").value(2))
            .andReturn();

        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");
        String api = base + "/" + id;
        String web = "/cursos/" + id;
        String location = creado.getResponse().getHeader("Location");
        assertNotNull(location, "Falta Location en la respuesta 201");
        assertTrue(location.endsWith(api), "Location no apunta al curso creado");

        mvc.perform(get(api).header("Authorization", lector))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value(titulo))
            .andExpect(jsonPath("$.categoriaNombre").value("Back-end"));
        mvc.perform(get(web)).andExpect(status().isOk())
            .andExpect(content().string(containsString(titulo)));

        String editado = titulo + " revisado";
        mvc.perform(put(api).header("Authorization", editor)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cursoJson(editado, 32)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value(editado))
            .andExpect(jsonPath("$.horas").value(32));
        mvc.perform(get(web)).andExpect(status().isOk())
            .andExpect(content().string(containsString(editado)));

        mvc.perform(delete(api).header("Authorization", editor))
            .andExpect(status().isNoContent());
        mvc.perform(get(api).header("Authorization", lector))
            .andExpect(status().isNotFound());
    }

    @Test
    void tituloDuplicadoEnApiDevuelve409YConservaElOriginal() throws Exception {
        String base = "/api/v1/cursos";
        String editor = bearerAdminDesdeHttp();
        String titulo = "TechLab S16 dup " + UUID.randomUUID();

        MvcResult creado = mvc.perform(post(base).header("Authorization", editor)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cursoJson(titulo, 24)))
            .andExpect(status().isCreated())
            .andReturn();
        Number id = JsonPath.read(creado.getResponse().getContentAsString(), "$.id");

        mvc.perform(post(base).header("Authorization", editor)
                .contentType(MediaType.APPLICATION_JSON)
                .content(cursoJson(titulo, 40)))
            .andExpect(status().isConflict());

        mvc.perform(get(base + "/" + id).header("Authorization", editor))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value(titulo))
            .andExpect(jsonPath("$.horas").value(24))
            .andExpect(jsonPath("$.categoriaNombre").value("Back-end"));
    }
}
