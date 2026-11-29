package pe.edu.utp.techlab.security;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.JwtConfig;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.controller.CourseApiExceptionHandler;
import pe.edu.utp.techlab.controller.CourseController;
import pe.edu.utp.techlab.dto.CategoryCountDto;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.dto.CourseSummaryDto;
import pe.edu.utp.techlab.service.CourseService;

/**
 * Frontera de la API con JWT firmados de verdad: los tokens atraviesan el JwtDecoder real
 * (firma, iss, aud, exp, roles). No usa base de datos.
 */
@WebMvcTest({
    CourseController.class,
    CourseApiExceptionHandler.class
})
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(locations = "classpath:jwt-test.properties")
class ApiSecurityTests {
    private static final String ISSUER = "https://techlab.local";
    private static final String AUDIENCE = "techlab-api";
    private static final List<String> USER = List.of("ROLE_USER");
    private static final List<String> ADMIN = List.of("ROLE_USER", "ROLE_ADMIN");
    private static final String BODY = """
        {"titulo":"Seguridad API","horas":24,"categoriaId":2}
        """;

    @Autowired private MockMvc mvc;
    @Autowired private JwtEncoder encoder;
    @MockitoBean private CourseService service;
    @MockitoBean private UserDetailsService users; // requerido por SecurityConfig

    @BeforeEach
    void prepararDatos() {
        given(service.buscar("", null, null)).willReturn(List.of(
            new CourseDto(1L, "Spring Boot", 32, 2L, "Back-end")));
        given(service.crear(any(CourseInputDto.class))).willReturn(
            new CourseDto(9L, "Seguridad API", 24, 2L, "Back-end"));
        given(service.resumenPorCategoria()).willReturn(new CourseSummaryDto(3L, List.of(
            new CategoryCountDto("Back-end", 1L), new CategoryCountDto("Front-end", 2L))));
    }

    private String sign(JwtEncoder signer, String issuer, String audience,
                        Instant issued, Instant expires, List<String> roles) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer)
            .subject("prueba").audience(List.of(audience))
            .issuedAt(issued).expiresAt(expires)
            .claim("roles", roles).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return "Bearer " + signer.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private String bearer(List<String> roles) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        return sign(encoder, ISSUER, AUDIENCE, now, now.plusSeconds(600), roles);
    }

    @Test
    void sinTokenResponde401ConBearer() throws Exception {
        mvc.perform(get("/api/v1/cursos"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string("WWW-Authenticate", org.hamcrest.Matchers.startsWith("Bearer")));
    }

    @Test
    void basicYaNoAutenticaLaApi() throws Exception {
        mvc.perform(get("/api/v1/cursos").with(httpBasic("docente", "cualquier-clave")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void lecturaConUserYAdmin() throws Exception {
        mvc.perform(get("/api/v1/cursos").header("Authorization", bearer(USER)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].titulo").value("Spring Boot"));
        mvc.perform(get("/api/v1/cursos").header("Authorization", bearer(ADMIN)))
            .andExpect(status().isOk());
        mvc.perform(head("/api/v1/cursos").header("Authorization", bearer(USER)))
            .andExpect(status().isOk());
    }

    @Test
    void escrituraConUserEsProhibida() throws Exception {
        mvc.perform(post("/api/v1/cursos").header("Authorization", bearer(USER))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/cursos/1").header("Authorization", bearer(USER)))
            .andExpect(status().isForbidden());
    }

    @Test
    void escrituraConAdminLlegaAlControlador() throws Exception {
        mvc.perform(post("/api/v1/cursos").header("Authorization", bearer(ADMIN))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/cursos").header("Authorization", bearer(ADMIN))
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void metodosNoHabilitadosSeDeniegan() throws Exception {
        mvc.perform(patch("/api/v1/cursos/1").header("Authorization", bearer(ADMIN))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
    }

    @Test
    void tokensInvalidosResponden401() throws Exception {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        JwtEncoder attacker = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec(new byte[32], "HmacSHA256"))
            .algorithm(MacAlgorithm.HS256).build();
        List<String> invalid = List.of(
            sign(encoder, ISSUER, AUDIENCE, now.minusSeconds(600), now.minusSeconds(300), USER),
            sign(encoder, ISSUER, "otro-servicio", now, now.plusSeconds(600), USER),
            sign(encoder, "https://otro.local", AUDIENCE, now, now.plusSeconds(600), USER),
            sign(attacker, ISSUER, AUDIENCE, now, now.plusSeconds(600), USER),
            sign(encoder, ISSUER, AUDIENCE, now, now.plusSeconds(3600), USER),
            sign(encoder, ISSUER, AUDIENCE, now, now.plusSeconds(600), List.of("ROLE_ROOT")),
            "Bearer no-es-un-jwt");
        for (String token : invalid) {
            mvc.perform(get("/api/v1/cursos").header("Authorization", token))
                .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void apiNoCreaSesion() throws Exception {
        mvc.perform(get("/api/v1/cursos").header("Authorization", bearer(USER)))
            .andExpect(status().isOk())
            .andExpect(result -> assertNull(result.getRequest().getSession(false)));
    }

    // Resumen del catálogo: GET /api/v1/cursos/resumen

    @Test
    void resumenSinTokenResponde401() throws Exception {
        mvc.perform(get("/api/v1/cursos/resumen"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void resumenConUserYAdminResponde200() throws Exception {
        for (List<String> roles : List.of(USER, ADMIN)) {
            mvc.perform(get("/api/v1/cursos/resumen").header("Authorization", bearer(roles)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCursos").value(3))
                .andExpect(jsonPath("$.porCategoria[0].categoria").value("Back-end"))
                .andExpect(jsonPath("$.porCategoria[0].cantidad").value(1));
        }
    }

    @Test
    void resumenConAudienciaOFirmaIncorrectaResponde401() throws Exception {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        JwtEncoder attacker = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec(new byte[32], "HmacSHA256"))
            .algorithm(MacAlgorithm.HS256).build();
        mvc.perform(get("/api/v1/cursos/resumen").header("Authorization",
                sign(encoder, ISSUER, "otro-servicio", now, now.plusSeconds(600), USER)))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/cursos/resumen").header("Authorization",
                sign(attacker, ISSUER, AUDIENCE, now, now.plusSeconds(600), USER)))
            .andExpect(status().isUnauthorized());
    }
}
