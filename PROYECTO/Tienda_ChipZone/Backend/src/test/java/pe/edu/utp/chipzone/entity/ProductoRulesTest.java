package pe.edu.utp.chipzone.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Prueba unitaria pura: sin Spring, sin servidor y sin base de datos. */
class ProductoRulesTest {

    @Test
    void normalizaNombreYMarca() {
        assertEquals("RTX 5060", ProductoRules.normalizarNombre("  RTX 5060  "));
        assertEquals("asus", ProductoRules.normalizarMarca(" ASUS "));
    }

    @Test
    void nombreCompletoVacioUsaElNombre() {
        assertEquals("Echo Dot", ProductoRules.normalizarNombreCompleto("  ", " Echo Dot "));
    }

    @Test
    void rechazaTextosVaciosOLargos() {
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.normalizarNombre(" "));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.normalizarNombre("x".repeat(121)));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.normalizarMarca(null));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.normalizarMarca("m".repeat(41)));
    }

    @Test
    void precioEnRango() {
        assertEquals(1, ProductoRules.validarPrecio(1));
        assertEquals(1_000_000, ProductoRules.validarPrecio(1_000_000));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.validarPrecio(0));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.validarPrecio(-5));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.validarPrecio(1_000_001));
    }

    @Test
    void descuentoOpcionalEntre0y100() {
        assertNull(ProductoRules.validarDescuento(null));
        assertEquals(100, ProductoRules.validarDescuento(100));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.validarDescuento(-1));
        assertThrows(IllegalArgumentException.class, () -> ProductoRules.validarDescuento(101));
    }

    @Test
    void categoriaObligatoria() {
        assertThrows(NullPointerException.class, () -> ProductoRules.exigirCategoria(null));
    }
}
