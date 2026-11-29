package pe.edu.utp.techlab.security;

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
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.controller.ProfileController;
import pe.edu.utp.techlab.web.GlobalViewModel;

/** Reto semana 13: /perfil privado que solo muestra el nombre autenticado. */
@WebMvcTest({
    ProfileController.class,
    GlobalViewModel.class
})
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "app.security.demo-username=docente",
    "app.security.demo-password=Laboratorio-S13-Temporal!"
})
class ProfileSecurityTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void perfilAnonimoRedirigeAlLogin() throws Exception {
        mvc.perform(get("/perfil"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void perfilAutenticadoMuestraSoloElNombre() throws Exception {
        mvc.perform(get("/perfil").with(user("docente")))
            .andExpect(status().isOk())
            .andExpect(view().name("perfil"))
            .andExpect(content().string(containsString("docente")))
            .andExpect(content().string(not(containsString("JSESSIONID"))));
    }
}
