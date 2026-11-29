package pe.edu.utp.techlab.security;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.controller.*;
import pe.edu.utp.techlab.dto.*;
import pe.edu.utp.techlab.service.CourseService;
@WebMvcTest({CourseViewController.class, LoginController.class, PerfilController.class})
@Import(SecurityConfig.class)
class WebSecurityTests {
 @org.springframework.test.context.bean.override.mockito.MockitoBean org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;
 @org.springframework.test.context.bean.override.mockito.MockitoBean org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter jwtConverter;
 @Test void estudianteNoGestiona() throws Exception { mvc.perform(get("/cursos/nuevo").with(user("estudiante").roles("USER"))).andExpect(status().isForbidden()); }
 @Test void perfilEstudiante() throws Exception { mvc.perform(get("/perfil").with(user("estudiante").roles("USER"))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Estudiante"))); }
 @Test void perfilAdmin() throws Exception { mvc.perform(get("/perfil").with(user("admin").roles("ADMIN"))).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Administrador"))); }
 @MockitoBean org.springframework.security.core.userdetails.UserDetailsService users;
 @Autowired MockMvc mvc;
 @Autowired org.springframework.security.crypto.password.PasswordEncoder encoder;
 @BeforeEach void identidad() {
  given(users.loadUserByUsername("docente")).willReturn(org.springframework.security.core.userdetails.User.withUsername("docente").password(encoder.encode("fixture-only")).roles("USER", "ADMIN").build());
 }
 @MockitoBean CourseService service;
 @BeforeEach void datos() {
  given(service.buscar("", null, null)).willReturn(List.of());
  given(service.listarCategorias()).willReturn(List.of(new CategoryDto(2L,"Back-end")));
 }
 @Test void catalogoEsPublico() throws Exception { mvc.perform(get("/cursos")).andExpect(status().isOk()).andExpect(view().name("cursos/lista")); }
 @Test void formularioProtegido() throws Exception { mvc.perform(get("/cursos/nuevo")).andExpect(status().isFound()).andExpect(redirectedUrlPattern("**/login")); }
 @Test void usuarioAutenticado() throws Exception { mvc.perform(get("/cursos/nuevo").with(user("docente").roles("ADMIN"))).andExpect(status().isOk()).andExpect(view().name("cursos/formulario")); }
 @Test void postSinCsrf() throws Exception { mvc.perform(post("/cursos").with(user("docente").roles("ADMIN"))).andExpect(status().isForbidden()); }
 @Test void postConCsrf() throws Exception {
  given(service.crear(any(CourseInputDto.class))).willReturn(new CourseDto(8L,"Seguridad web",24,2L,"Back-end"));
  mvc.perform(post("/cursos").with(user("docente").roles("ADMIN")).with(csrf()).param("titulo","Seguridad web").param("horas","24").param("categoriaId","2")).andExpect(status().isFound()).andExpect(redirectedUrl("/cursos/8"));
 }
 @Test void perfilAnonimo() throws Exception { mvc.perform(get("/perfil")).andExpect(status().isFound()).andExpect(redirectedUrlPattern("**/login")); }
 @Test void perfilAutenticado() throws Exception { mvc.perform(get("/perfil").with(user("docente").roles("ADMIN"))).andExpect(status().isOk()).andExpect(view().name("perfil")).andExpect(content().string(org.hamcrest.Matchers.containsString("docente"))); }
 @Test void loginIncorrecto() throws Exception { mvc.perform(post("/login").with(csrf()).param("username","docente").param("password","incorrecta")).andExpect(redirectedUrl("/login?error")); }
 @Test void loginYLogout() throws Exception {
  var result = mvc.perform(post("/login").with(csrf()).param("username","docente").param("password","fixture-only")).andExpect(redirectedUrl("/cursos")).andReturn();
  var session = (org.springframework.mock.web.MockHttpSession) result.getRequest().getSession(false);
  mvc.perform(get("/perfil").session(session)).andExpect(status().isOk());
  mvc.perform(post("/logout").session(session).with(csrf())).andExpect(redirectedUrl("/login?logout"));
  org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
 }
}
