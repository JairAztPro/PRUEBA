package pe.edu.utp.chipzone.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.utp.chipzone.dto.ProductoDto;
import pe.edu.utp.chipzone.repository.ProductoRepository;
import pe.edu.utp.chipzone.service.ProductoService;

/**
 * Pruebas contra MySQL real (Docker). Verifican que Flyway aplico V1 y V2
 * y que Hibernate (ddl-auto=validate) mapea correctamente el esquema.
 */
@SpringBootTest
@ActiveProfiles("test")
class ProductoPersistenceIntegrationTests {

    @Autowired
    private ProductoService service;

    @Autowired
    private ProductoRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void flywayCargaElCatalogoInicial() {
        assertEquals(53L, service.cantidad());

        List<String> primeros = service.buscar("", "").stream()
                .limit(3)
                .map(ProductoDto::nombre)
                .toList();

        assertEquals(
                List.of("ROG Strix B550-F", "RTX 4060 Gaming", "FURY Impact DDR4 16GB"),
                primeros);
    }

    @Test
    void flywayRegistroLasMigracionesAplicadas() {
        Integer exitosas = jdbc.queryForObject(
                "select count(*) from flyway_schema_history where success = 1", Integer.class);
        assertEquals(8, exitosas);
    }

    @Test
    void repositorioFiltraPorCategoriaSinDistinguirMayusculas() {
        var gaming = repository.findByCategoria_NombreIgnoreCaseOrderByIdAsc("GAMING");
        assertEquals(15, gaming.size());
        assertEquals(1L, gaming.getFirst().getId());
    }

    @Test
    void repositorioBuscaPorNombreOMarca() {
        var resultado = repository.buscar("ryzen", "");
        assertEquals(1, resultado.size());
        assertEquals("Ryzen 7 5800X3D", resultado.getFirst().getNombre());
    }

    @Test
    void coleccionesSeCargaDentroDeLaTransaccionDelServicio() {
        var rtx = service.buscarPorId(2L).orElseThrow();
        assertEquals(3, rtx.imagenes().size());
        assertEquals(3, rtx.etiquetas().size());
        assertEquals(5, rtx.especificaciones().size());
        assertEquals("Arquitectura", rtx.especificaciones().getFirst().clave());
    }

    @Test
    void productosConFotoPropiaUsanRutasDelBackend() {
        var placa = service.buscarPorId(1L).orElseThrow();
        assertEquals(List.of("/img/productos/1-rog-strix-b550-f.png", "/img/productos/2-rog-strix-b550-f.png"),
                placa.imagenes());
        Integer rotas = jdbc.queryForObject(
                "select count(*) from producto_imagenes where url like '/images/%'", Integer.class);
        assertEquals(0, rotas, "Las rutas /images/... inexistentes se eliminaron");
    }

    @Test
    void productosDeEjemploSeConviertenEnModelosReales() {
        var s25Ultra = service.buscarPorId(22L).orElseThrow();
        assertEquals("Galaxy S25 Ultra", s25Ultra.nombre());
        assertEquals("samsung", s25Ultra.marca());
        assertEquals("celulares", s25Ultra.categoria());
        assertEquals(List.of("/img/productos/1-samsung-galaxy-s25-ultra.webp"), s25Ultra.imagenes());

        var ram = service.buscarPorId(3L).orElseThrow();
        assertEquals("kingston", ram.marca());
        assertEquals(1, ram.imagenes().size(), "El producto 3 conserva su imagen");
    }

    @Test
    void marcaDelProductoCoincideConSuFoto() {
        var laptop = service.buscarPorId(13L).orElseThrow();
        assertEquals("lenovo", laptop.marca());
        assertEquals("laptops", laptop.categoria());
        assertTrue(laptop.imagenes().getFirst().contains("lenovo"));

        var audifonos = service.buscarPorId(31L).orElseThrow();
        assertEquals("jbl", audifonos.marca());
        assertTrue(audifonos.imagenes().getFirst().contains("jbl"));

        var gabinete = service.buscarPorId(39L).orElseThrow();
        assertEquals("antryx", gabinete.marca());
        assertTrue(gabinete.imagenes().getFirst().contains("antryx"));
    }
}
