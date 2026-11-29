package pe.edu.utp.techlab.controller;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.dto.CourseInputDto;
import pe.edu.utp.techlab.service.CourseService;

@WebMvcTest(CourseController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "app.security.demo-username=docente",
    "app.security.demo-password=Laboratorio-S13-Temporal!"
})
class CourseControllerTests {
    @Autowired private MockMvc mvc;
    @MockitoBean private CourseService service;
    @Test void postValidoCreaCursoRelacionado() throws Exception {
        given(service.crear(any(CourseInputDto.class))).willReturn(new CourseDto(4L,"Java profesional",24,2L,"Back-end"));
        mvc.perform(post("/api/v1/cursos").with(httpBasic("docente", "Laboratorio-S13-Temporal!")).contentType(MediaType.APPLICATION_JSON).content("""
            {"titulo":"Java profesional","horas":24,"categoriaId":2}
            """))
            .andExpect(status().isCreated()).andExpect(header().string("Location", endsWith("/api/v1/cursos/4")))
            .andExpect(jsonPath("$.categoriaId").value(2)).andExpect(jsonPath("$.categoriaNombre").value("Back-end"));
    }
    @Test void postInvalidoDevuelveErroresPorCampo() throws Exception {
        mvc.perform(post("/api/v1/cursos").with(httpBasic("docente", "Laboratorio-S13-Temporal!")).contentType(MediaType.APPLICATION_JSON).content("""
            {"titulo":" ","horas":0,"categoriaId":null}
            """))
            .andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.title").value("Datos inválidos")).andExpect(jsonPath("$.errors.titulo").exists())
            .andExpect(jsonPath("$.errors.horas").exists()).andExpect(jsonPath("$.errors.categoriaId").exists());
    }
}
