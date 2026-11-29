package pe.edu.utp.techlab.persistence;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.techlab.service.CourseService;

@SpringBootTest
@TestPropertySource(locations = "classpath:jwt-test.properties")
@Transactional
class CoursePersistenceIntegrationTests {
    @Autowired private CourseService service;
    @Test void catalogoInicialMantieneCursosYCategorias() {
        var courses = service.buscar("");
        assertTrue(courses.size() >= 3);
        assertTrue(courses.stream().anyMatch(c -> c.titulo().equals("HTML y CSS") && c.categoriaNombre().equals("Front-end")));
        assertTrue(courses.stream().anyMatch(c -> c.titulo().equals("Spring Boot") && c.categoriaNombre().equals("Back-end")));
    }
    @Test void resumenPorCategoriaCuadraConElTotal() {
        var resumen = service.resumenPorCategoria();
        assertEquals(service.cantidad(), resumen.totalCursos());
        long suma = resumen.porCategoria().stream().mapToLong(c -> c.cantidad()).sum();
        assertEquals(resumen.totalCursos(), suma);
        assertTrue(resumen.porCategoria().stream().anyMatch(c -> c.categoria().equals("Back-end")));
    }
}
