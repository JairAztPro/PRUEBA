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
@WebMvcTest({CourseController.class, CourseApiExceptionHandler.class})
@Import(SecurityConfig.class)
class ApiSecurityTests {
 @org.springframework.test.context.bean.override.mockito.MockitoBean org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;
 @org.springframework.test.context.bean.override.mockito.MockitoBean org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter jwtConverter;
 @MockitoBean org.springframework.security.core.userdetails.UserDetailsService users;
 @Autowired MockMvc mvc;
 @Autowired org.springframework.security.crypto.password.PasswordEncoder encoder;
 @BeforeEach void identidad() {
  given(users.loadUserByUsername("docente")).willReturn(org.springframework.security.core.userdetails.User.withUsername("docente").password(encoder.encode("fixture-only")).roles("USER", "ADMIN").build());
 }
 @MockitoBean CourseService service;
 @Test void sinCredenciales() throws Exception { mvc.perform(get("/api/v1/cursos")).andExpect(status().isUnauthorized()).andExpect(header().exists("WWW-Authenticate")); }
 @Test void bearerAutorizado() throws Exception {
  given(service.buscar("",null,null)).willReturn(List.of(new CourseDto(1L,"Spring Boot",32,2L,"Back-end")));
  var result=mvc.perform(get("/api/v1/cursos").with(jwt().authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")))).andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").value("Spring Boot")).andReturn();
  org.junit.jupiter.api.Assertions.assertNull(result.getRequest().getSession(false));
 }
 @Test void basicCorrectoRechazado() throws Exception { mvc.perform(get("/api/v1/cursos").with(httpBasic("docente","fixture-only"))).andExpect(status().isUnauthorized()); }
 @Test void basicIncorrecto() throws Exception { mvc.perform(get("/api/v1/cursos").with(httpBasic("docente","incorrecta"))).andExpect(status().isUnauthorized()); }
}
