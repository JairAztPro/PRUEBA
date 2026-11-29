package pe.edu.utp.techlab.security;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.JwtConfig;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.controller.TokenController;
import pe.edu.utp.techlab.security.dto.TokenResponse;
import pe.edu.utp.techlab.security.service.TokenService;

/** Contrato HTTP del endpoint de emisión (sin base de datos). */
@WebMvcTest(TokenController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(locations = "classpath:jwt-test.properties")
class TokenControllerTests {
    @Autowired private MockMvc mvc;
    @MockitoBean private TokenService tokens;
    @MockitoBean private UserDetailsService users; // requerido por SecurityConfig

    @Test
    void credencialesValidasDevuelvenTokenSinCache() throws Exception {
        given(tokens.issue("estudiante", "clave-valida-15"))
            .willReturn(new TokenResponse("x.y.z", "Bearer", 600));
        mvc.perform(post("/api/v1/auth/token").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"estudiante\",\"password\":\"clave-valida-15\"}"))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", containsString("no-store")))
            .andExpect(jsonPath("$.token_type").value("Bearer"))
            .andExpect(jsonPath("$.expires_in").value(600));
    }

    @Test
    void credencialesInvalidasDevuelven401() throws Exception {
        given(tokens.issue("estudiante", "incorrecta"))
            .willThrow(new BadCredentialsException("Credenciales inválidas"));
        mvc.perform(post("/api/v1/auth/token").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"estudiante\",\"password\":\"incorrecta\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string("Cache-Control", containsString("no-store")));
    }

    @Test
    void cuerpoInvalidoDevuelve400() throws Exception {
        mvc.perform(post("/api/v1/auth/token").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"\",\"password\":\"\"}"))
            .andExpect(status().isBadRequest());
    }
}
