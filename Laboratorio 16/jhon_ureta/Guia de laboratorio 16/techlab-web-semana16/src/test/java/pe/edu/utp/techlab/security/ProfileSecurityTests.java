package pe.edu.utp.techlab.security;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.JwtConfig;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.controller.ProfileController;
import pe.edu.utp.techlab.web.GlobalViewModel;

/** Reto semana 14: /perfil privado con nombre y etiqueta de rol comprensible. */
@WebMvcTest({
    ProfileController.class,
    GlobalViewModel.class
})
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(locations = "classpath:jwt-test.properties")
class ProfileSecurityTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserDetailsService users; // requerido por SecurityConfig

    @Test
    void perfilAnonimoRedirigeAlLogin() throws Exception {
        mvc.perform(get("/perfil"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void perfilUserMuestraEstudiante() throws Exception {
        mvc.perform(get("/perfil").with(user("estudiante").roles("USER")))
            .andExpect(status().isOk())
            .andExpect(view().name("perfil"))
            .andExpect(content().string(allOf(
                containsString("estudiante"),
                containsString("Estudiante"),
                not(containsString("Administrador")),
                not(containsString("ROLE_")))));
    }

    @Test
    void perfilAdminMuestraAdministrador() throws Exception {
        mvc.perform(get("/perfil").with(user("admin").roles("USER", "ADMIN")))
            .andExpect(status().isOk())
            .andExpect(view().name("perfil"))
            .andExpect(content().string(allOf(
                containsString("Administrador"),
                not(containsString("ROLE_")),
                not(containsString("JSESSIONID")))));
    }
}
