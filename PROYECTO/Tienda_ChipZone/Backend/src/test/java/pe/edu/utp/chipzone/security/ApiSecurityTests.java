package pe.edu.utp.chipzone.security;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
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
import pe.edu.utp.chipzone.config.JwtConfig;
import pe.edu.utp.chipzone.config.SecurityConfig;
import pe.edu.utp.chipzone.controller.AuthController;
import pe.edu.utp.chipzone.controller.ProductoController;
import pe.edu.utp.chipzone.dto.CategoriaConteoDto;
import pe.edu.utp.chipzone.dto.ProductoDto;
import pe.edu.utp.chipzone.dto.ResumenProductosDto;
import pe.edu.utp.chipzone.dto.ProductoInputDto;
import pe.edu.utp.chipzone.security.service.RegistroService;
import pe.edu.utp.chipzone.security.service.TokenService;
import pe.edu.utp.chipzone.service.ProductoService;

/**
 * Frontera de la API con JWT firmados de verdad: cada token atraviesa el JwtDecoder real
 * (firma, emisor, audiencia, vencimiento y roles). No usa base de datos.
 */
@WebMvcTest({ProductoController.class, AuthController.class})
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(locations = "classpath:jwt-test.properties")
class ApiSecurityTests {
    private static final String ISSUER = "https://chipzone.local";
    private static final String AUDIENCE = "chipzone-tienda";
    private static final List<String> CLIENTE = List.of("ROLE_CLIENTE");
    private static final List<String> ADMIN = List.of("ROLE_ADMIN");
    private static final String BODY = """
        {"nombre":"Mouse Nuevo","marca":"msi","categoriaId":1,"precio":89,"stock":true}
        """;

    @Autowired private MockMvc mvc;
    @Autowired private JwtEncoder encoder;
    @MockitoBean private ProductoService service;
    @MockitoBean private TokenService tokens;
    @MockitoBean private RegistroService registro;
    @MockitoBean private UserDetailsService users;

    @BeforeEach
    void prepararDatos() {
        ProductoDto mouse = new ProductoDto(9L, "Mouse Nuevo", "Mouse Nuevo", "msi", "accesorios", 1L,
                89, null, true, null, null, List.of(), List.of(), List.of());
        given(service.buscar("", "")).willReturn(List.of(mouse));
        given(service.crear(any(ProductoInputDto.class))).willReturn(mouse);
        given(service.resumen()).willReturn(new ResumenProductosDto(3L, List.of(
                new CategoriaConteoDto("accesorios", 2L), new CategoriaConteoDto("gaming", 1L))));
    }

    private String firmar(JwtEncoder firmante, String audiencia, Instant emitido, Instant vence,
                          List<String> roles) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(ISSUER)
                .subject("cliente@correo.pe").audience(List.of(audiencia))
                .issuedAt(emitido).expiresAt(vence)
                .claim("roles", roles).claim("nombre", "Ana").build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return "Bearer " + firmante.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private String token(List<String> roles) {
        Instant ahora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        return firmar(encoder, AUDIENCE, ahora, ahora.plusSeconds(600), roles);
    }

    @Test
    void catalogoEsPublicoSinToken() throws Exception {
        mvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Mouse Nuevo"));
    }

    @Test
    void escribirProductosExigeTokenDeAdmin() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", containsString("Bearer")));

        mvc.perform(post("/api/v1/productos").header("Authorization", token(CLIENTE))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/v1/productos/9").header("Authorization", token(CLIENTE)))
                .andExpect(status().isForbidden());
        verify(service, never()).eliminar(9L);

        mvc.perform(post("/api/v1/productos").header("Authorization", token(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated());
    }

    @Test
    void tokensAlteradosOVencidosSeRechazan() throws Exception {
        Instant ahora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        JwtEncoder otraClave = NimbusJwtEncoder.withSecretKey(new SecretKeySpec(
                "otra-clave-de-32-bytes-para-test!".getBytes(), "HmacSHA256"))
                .algorithm(MacAlgorithm.HS256).build();

        List<String> invalidos = List.of(
                firmar(otraClave, AUDIENCE, ahora, ahora.plusSeconds(600), ADMIN),    // firma ajena
                firmar(encoder, "otra-api", ahora, ahora.plusSeconds(600), ADMIN),    // otra audiencia
                firmar(encoder, AUDIENCE, ahora.minusSeconds(7300), ahora.minusSeconds(100), ADMIN), // vencido
                firmar(encoder, AUDIENCE, ahora, ahora.plusSeconds(86400), ADMIN),    // dura más que el máximo (15 min)
                firmar(encoder, AUDIENCE, ahora, ahora.plusSeconds(600), List.of("ROLE_USER"))); // rol desconocido

        for (String token : invalidos) {
            mvc.perform(post("/api/v1/productos").header("Authorization", token)
                            .contentType(MediaType.APPLICATION_JSON).content(BODY))
                    .andExpect(status().isUnauthorized());
        }
        verify(service, never()).crear(any(ProductoInputDto.class));
    }

    @Test
    void miCuentaExigeTokenYDevuelveElRol() throws Exception {
        mvc.perform(get("/api/v1/auth/yo"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/v1/auth/yo").header("Authorization", token(CLIENTE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("cliente@correo.pe"))
                .andExpect(jsonPath("$.nombre").value("Ana"))
                .andExpect(jsonPath("$.roles[0]").value("CLIENTE"));
    }

    @Test
    void registroConDatosInvalidosDevuelve400PorCampo() throws Exception {
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"correo\":\"no-es-correo\",\"password\":\"corta\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nombre").isArray())
                .andExpect(jsonPath("$.errors.correo").isArray())
                .andExpect(jsonPath("$.errors.password").isArray());
        verify(registro, never()).registrarCliente(any());
    }

    @Test
    void laTiendaPuedeLlamarALaApiDesdeOtroOrigen() throws Exception {
        mvc.perform(options("/api/v1/auth/login")
                        .header("Origin", "http://127.0.0.1:5501")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5501"));

        mvc.perform(options("/api/v1/productos")
                        .header("Origin", "http://sitio-desconocido.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    // ---- Reto de la semana 15: GET /api/v1/productos/resumen ----

    @Test
    void resumenExigeTokenDeClienteOAdmin() throws Exception {
        mvc.perform(get("/api/v1/productos/resumen"))
                .andExpect(status().isUnauthorized());

        for (List<String> roles : List.of(CLIENTE, ADMIN)) {
            mvc.perform(get("/api/v1/productos/resumen").header("Authorization", token(roles)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total").value(3))
                    .andExpect(jsonPath("$.porCategoria[0].categoria").value("accesorios"))
                    .andExpect(jsonPath("$.porCategoria[0].cantidad").value(2));
        }
    }

    @Test
    void resumenRechazaTokenDeOtraAudienciaOFirma() throws Exception {
        Instant ahora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        JwtEncoder otraClave = NimbusJwtEncoder.withSecretKey(new SecretKeySpec(
                "otra-clave-de-32-bytes-para-test!".getBytes(), "HmacSHA256"))
                .algorithm(MacAlgorithm.HS256).build();

        mvc.perform(get("/api/v1/productos/resumen")
                        .header("Authorization", firmar(encoder, "otra-api", ahora, ahora.plusSeconds(600), CLIENTE)))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/productos/resumen")
                        .header("Authorization", firmar(otraClave, AUDIENCE, ahora, ahora.plusSeconds(600), CLIENTE)))
                .andExpect(status().isUnauthorized());
    }
}
