package pe.edu.utp.chipzone.security;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.chipzone.config.JwtConfig;
import pe.edu.utp.chipzone.config.SecurityConfig;
import pe.edu.utp.chipzone.controller.LoginController;
import pe.edu.utp.chipzone.controller.PerfilController;
import pe.edu.utp.chipzone.controller.PortalController;
import pe.edu.utp.chipzone.controller.ProductoVistaController;
import pe.edu.utp.chipzone.service.ProductoService;

/** Panel Thymeleaf: solo ADMIN entra a /admin; formulario de login, logout por POST y CSRF. */
@WebMvcTest({ProductoVistaController.class, PortalController.class, LoginController.class,
        PerfilController.class})
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(locations = "classpath:jwt-test.properties")
class WebSecurityTests {

    @Autowired private MockMvc mvc;
    @MockitoBean private ProductoService service;
    @MockitoBean private UserDetailsService users;

    @BeforeEach
    void prepararDatos() {
        given(service.buscar("", "")).willReturn(List.of());
        given(service.categorias()).willReturn(List.of());
    }

    @Test
    void anonimoEsEnviadoAlLogin() throws Exception {
        mvc.perform(get("/admin/productos"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login"));
        mvc.perform(get("/"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void paginaDeLoginEsPublicaYTraeTokenCsrf() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Iniciar sesión")))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    void clienteNoEntraAlPanel() throws Exception {
        mvc.perform(get("/admin/productos").with(user("cliente@correo.pe").roles("CLIENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminEntraYVeSuSesion() throws Exception {
        mvc.perform(get("/admin/productos").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cerrar sesión")))
                .andExpect(content().string(containsString("Administrador")));
    }

    @Test
    void eliminarSinTokenCsrfSeRechaza() throws Exception {
        mvc.perform(post("/admin/productos/1/eliminar").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
        verify(service, never()).eliminar(anyLong());
    }

    @Test
    void logoutPorPostCierraLaSesion() throws Exception {
        mvc.perform(post("/logout").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void fotosDeProductoSonPublicas() throws Exception {
        mvc.perform(get("/img/productos/1-rog-strix-b550-f.png"))
                .andExpect(status().isOk());
    }

    // ---- Retos de las semanas 13 y 14: página privada /perfil ----

    @Test
    void perfilAnonimoRedirigeAlLogin() throws Exception {
        mvc.perform(get("/perfil"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void perfilDeClienteMuestraSoloNombreYRol() throws Exception {
        mvc.perform(get("/perfil").with(user("ana@correo.pe").password("no-se-muestra").roles("CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(view().name("perfil"))
                .andExpect(content().string(containsString("ana@correo.pe")))
                .andExpect(content().string(containsString("Cliente")))
                .andExpect(content().string(not(containsString("ROLE_"))))
                .andExpect(content().string(not(containsString("no-se-muestra"))))
                .andExpect(content().string(not(containsString("JSESSIONID"))));
    }

    @Test
    void perfilDeAdminMuestraSuRol() throws Exception {
        mvc.perform(get("/perfil").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("perfil"))
                .andExpect(content().string(containsString("Administrador")))
                .andExpect(content().string(containsString("Mi sesión")));
    }
}
