package pe.edu.utp.chipzone.entity;

import java.util.Locale;
import java.util.Objects;

/**
 * Invariantes del producto (guía integradora, capítulo 8). Se aplican dentro de la entidad,
 * así que se cumplen aunque otra capa la use sin pasar por la validación del DTO.
 * Son funciones puras: se prueban sin Spring ni base de datos.
 */
public final class ProductoRules {
    public static final int PRECIO_MAXIMO = 1_000_000;

    private ProductoRules() {
    }

    public static String normalizarNombre(String nombre) {
        String limpio = texto(nombre, "El nombre es obligatorio");
        if (limpio.length() > 120) {
            throw new IllegalArgumentException("El nombre admite hasta 120 caracteres");
        }
        return limpio;
    }

    /** Si falta, se usa el nombre corto. */
    public static String normalizarNombreCompleto(String nombreCompleto, String nombre) {
        String limpio = nombreCompleto == null ? "" : nombreCompleto.strip();
        if (limpio.isEmpty()) {
            return normalizarNombre(nombre);
        }
        if (limpio.length() > 200) {
            throw new IllegalArgumentException("El nombre completo admite hasta 200 caracteres");
        }
        return limpio;
    }

    /** La marca se guarda siempre en minúsculas para que el filtro por marca sea consistente. */
    public static String normalizarMarca(String marca) {
        String limpio = texto(marca, "La marca es obligatoria").toLowerCase(Locale.ROOT);
        if (limpio.length() > 40) {
            throw new IllegalArgumentException("La marca admite hasta 40 caracteres");
        }
        return limpio;
    }

    /** Precio entero en soles, entre 1 y 1 000 000. */
    public static int validarPrecio(int precio) {
        if (precio < 1 || precio > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("Precio inválido");
        }
        return precio;
    }

    /** Descuento opcional: null o un porcentaje entre 0 y 100. */
    public static Integer validarDescuento(Integer descuento) {
        if (descuento != null && (descuento < 0 || descuento > 100)) {
            throw new IllegalArgumentException("Descuento inválido");
        }
        return descuento;
    }

    /** Genérico para no depender de JPA: así las reglas se compilan y prueban sin Maven. */
    public static <T> T exigirCategoria(T categoria) {
        return Objects.requireNonNull(categoria, "La categoría es obligatoria");
    }

    private static String texto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.strip();
    }
}
