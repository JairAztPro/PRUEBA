package pe.edu.utp.techlab.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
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
import pe.edu.utp.techlab.controller.CourseViewController;
import pe.edu.utp.techlab.controller.LoginController;
import pe.edu.utp.techlab.dto.CategoryDto;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;
import pe.edu.utp.techlab.web.GlobalViewModel;

/** Frontera web por rol. user(...) simula la identidad; el login real está en PersistentSecurityIntegrationTests. */
@WebMvcTest({
    CourseViewController.class,
    LoginController.class,
    GlobalViewModel.class
})
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(locations = "classpath:jwt-test.properties")
class WebSecurityTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CourseService service;

    @MockitoBean
    private UserDetailsService users; // requerido por SecurityConfig

    @BeforeEach
    void prepararDatos() {
        given(service.buscar("", null, null)).willReturn(List.of());
        given(service.listarCategorias()).willReturn(List.of(
            new CategoryDto(2L, "Back-end")
        ));
    }

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/cursos"))
            .andExpect(status().isOk())
            .andExpect(view().name("cursos/lista"));
    }

    @Test
    void loginEsPublico() throws Exception {
        mvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("auth/login"));
    }

    @Test
    void formularioProtegidoRedirigeAlLogin() throws Exception {
        mvc.perform(get("/cursos/nuevo"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void adminAbreFormulario() throws Exception {
        mvc.perform(get("/cursos/nuevo").with(user("admin").roles("USER", "ADMIN")))
            .andExpect(status().isOk())
            .andExpect(view().name("cursos/formulario"));
    }

    @Test
    void userNoAbreFormularioNiEdicion() throws Exception {
        mvc.perform(get("/cursos/nuevo").with(user("estudiante").roles("USER")))
            .andExpect(status().isForbidden());
        mvc.perform(get("/cursos/1/editar").with(user("estudiante").roles("USER")))
            .andExpect(status().isForbidden());
    }

    @Test
    void postSinCsrfEsRechazado() throws Exception {
        mvc.perform(post("/cursos")
                .with(user("admin").roles("USER", "ADMIN"))
                .param("titulo", "Seguridad web")
                .param("horas", "24")
                .param("categoriaId", "2"))
            .andExpect(status().isForbidden());
    }

    @Test
    void postAdminConCsrfContinuaAlControlador() throws Exception {
        given(service.crear(any(CourseInputDto.class)))
            .willReturn(new CourseDto(8L, "Seguridad web", 24, 2L, "Back-end"));

        mvc.perform(post("/cursos")
                .with(user("admin").roles("USER", "ADMIN"))
                .with(csrf())
                .param("titulo", "Seguridad web")
                .param("horas", "24")
                .param("categoriaId", "2"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/cursos/8"));
    }

    @Test
    void postUserConCsrfEsProhibido() throws Exception {
        mvc.perform(post("/cursos")
                .with(user("estudiante").roles("USER"))
                .with(csrf())
                .param("titulo", "Seguridad web")
                .param("horas", "24")
                .param("categoriaId", "2"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/cursos/1/eliminar")
                .with(user("estudiante").roles("USER"))
                .with(csrf()))
            .andExpect(status().isForbidden());
    }

    @Test
    void postAnonimoConCsrfRedirigeAlLogin() throws Exception {
        mvc.perform(post("/cursos")
                .with(csrf())
                .param("titulo", "Seguridad web")
                .param("horas", "24")
                .param("categoriaId", "2"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrlPattern("**/login"));
    }
}
