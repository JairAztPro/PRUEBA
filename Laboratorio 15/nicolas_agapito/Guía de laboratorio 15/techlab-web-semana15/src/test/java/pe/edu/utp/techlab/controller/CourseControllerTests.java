package pe.edu.utp.techlab.controller;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import pe.edu.utp.techlab.config.SecurityConfig;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;

@WebMvcTest(CourseController.class)
@Import(SecurityConfig.class)
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc(addFilters=false)
// Pruebas aisladas del controlador; la frontera se verifica en ApiSecurityTests.
class CourseControllerTests {
 @org.springframework.test.context.bean.override.mockito.MockitoBean org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;
 @org.springframework.test.context.bean.override.mockito.MockitoBean org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter jwtConverter;
 @MockitoBean org.springframework.security.core.userdetails.UserDetailsService users;
    @Autowired private MockMvc mvc;
    @MockitoBean private CourseService service;
    @Test void postValidoCreaCursoRelacionado() throws Exception {
        given(service.crear(any(CourseInputDto.class))).willReturn(new CourseDto(4L,"Java profesional",24,2L,"Back-end"));
        mvc.perform(post("/api/v1/cursos").with(user("docente").roles("USER")).contentType(MediaType.APPLICATION_JSON).content("""
            {"titulo":"Java profesional","horas":24,"categoriaId":2}
            """))
            .andExpect(status().isCreated()).andExpect(header().string("Location", endsWith("/api/v1/cursos/4")))
            .andExpect(jsonPath("$.categoriaId").value(2)).andExpect(jsonPath("$.categoriaNombre").value("Back-end"));
    }
    @Test void postInvalidoDevuelveErroresPorCampo() throws Exception {
        mvc.perform(post("/api/v1/cursos").with(user("docente").roles("USER")).contentType(MediaType.APPLICATION_JSON).content("""
            {"titulo":" ","horas":0,"categoriaId":null}
            """))
            .andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Datos inválidos")).andExpect(jsonPath("$.errors.titulo").exists())
            .andExpect(jsonPath("$.errors.horas").exists()).andExpect(jsonPath("$.errors.categoriaId").exists());
    }
}
