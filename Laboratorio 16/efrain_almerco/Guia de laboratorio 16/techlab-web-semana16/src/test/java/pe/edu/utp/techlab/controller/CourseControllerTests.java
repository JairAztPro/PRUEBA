package pe.edu.utp.techlab.controller;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import pe.edu.utp.techlab.config.JwtConfig;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;

/**
 * Contrato funcional del CRUD REST (201, 200, 204, 400, 405) con un ADMIN autorizado.
 * jwt() aísla la autorización; la validación real del token está en ApiSecurityTests
 * y JwtSecurityIntegrationTests.
 */
@WebMvcTest(CourseController.class)
@Import({SecurityConfig.class, JwtConfig.class})
@TestPropertySource(locations = "classpath:jwt-test.properties")
class CourseControllerTests {
    private static final RequestPostProcessor ADMIN =
        jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN"));

    @Autowired private MockMvc mvc;
    @MockitoBean private CourseService service;
    @MockitoBean private UserDetailsService users;

    @Test void postValidoCreaCursoRelacionado() throws Exception {
        given(service.crear(any(CourseInputDto.class))).willReturn(new CourseDto(4L,"Java profesional",24,2L,"Back-end"));
        mvc.perform(post("/api/v1/cursos").with(ADMIN).contentType(MediaType.APPLICATION_JSON).content("""
            {"titulo":"Java profesional","horas":24,"categoriaId":2}
            """))
            .andExpect(status().isCreated()).andExpect(header().string("Location", endsWith("/api/v1/cursos/4")))
            .andExpect(jsonPath("$.categoriaId").value(2)).andExpect(jsonPath("$.categoriaNombre").value("Back-end"));
    }
    @Test void postInvalidoDevuelveErroresPorCampo() throws Exception {
        mvc.perform(post("/api/v1/cursos").with(ADMIN).contentType(MediaType.APPLICATION_JSON).content("""
            {"titulo":" ","horas":0,"categoriaId":null}
            """))
            .andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Datos inválidos")).andExpect(jsonPath("$.errors.titulo").exists())
            .andExpect(jsonPath("$.errors.horas").exists()).andExpect(jsonPath("$.errors.categoriaId").exists());
    }
    @Test void putValidoActualizaCurso() throws Exception {
        given(service.actualizar(eq(4L), any(CourseInputDto.class))).willReturn(new CourseDto(4L,"Java avanzado",30,2L,"Back-end"));
        mvc.perform(put("/api/v1/cursos/4").with(ADMIN).contentType(MediaType.APPLICATION_JSON).content("""
            {"titulo":"Java avanzado","horas":30,"categoriaId":2}
            """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.titulo").value("Java avanzado"));
    }
    @Test void deleteEliminaCurso() throws Exception {
        mvc.perform(delete("/api/v1/cursos/4").with(ADMIN)).andExpect(status().isNoContent());
    }
    @Test void metodoNoMapeadoDevuelve405() throws Exception {
        mvc.perform(delete("/api/v1/cursos").with(ADMIN)).andExpect(status().isMethodNotAllowed());
    }
}
