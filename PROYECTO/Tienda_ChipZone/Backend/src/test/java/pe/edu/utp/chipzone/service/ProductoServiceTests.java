package pe.edu.utp.chipzone.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.utp.chipzone.dto.CategoriaDto;


/** Prueba el servicio contra MySQL real (requiere `docker compose up -d mysql`). */
@SpringBootTest
@ActiveProfiles("test")
class ProductoServiceTests {

    @Autowired
    private ProductoService service;

    @Test
    void consultaVaciaDevuelveTodos() {
        assertEquals(53, service.buscar("", "").size());
    }

    @Test
    void busquedaNormalizaEspaciosYMayusculas() {
        var resultado = service.buscar("  RYZEN ", "");
        assertEquals(1, resultado.size());
        assertEquals(4L, resultado.getFirst().id());
    }

    @Test
    void filtraPorCategoria() {
        assertEquals(15, service.buscar("", "gaming").size());
        assertEquals(17, service.buscar("", "Accesorios").size());
    }

    @Test
    void calculaElPrecioFinalConDescuento() {
        var conDescuento = service.buscarPorId(1L).orElseThrow();
        assertTrue(conDescuento.tieneDescuento());
        assertEquals(719, conDescuento.precioFinal());
        assertEquals(180, conDescuento.ahorro());

        var sinDescuento = service.buscarPorId(2L).orElseThrow();
        assertEquals(749, sinDescuento.precioFinal());
        assertEquals(0, sinDescuento.ahorro());
    }

    @Test
    void idDesconocidoNoExiste() {
        assertTrue(service.buscarPorId(999L).isEmpty());
    }

    @Test
    void listaLasCategoriasSinRepetir() {
       assertEquals(List.of("accesorios", "celulares", "computadoras", "gaming", "laptops"),
        service.categorias().stream().map(CategoriaDto::nombre).toList());
    }
}
