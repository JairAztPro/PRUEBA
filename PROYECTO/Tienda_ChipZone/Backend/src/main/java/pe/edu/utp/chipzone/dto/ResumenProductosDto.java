package pe.edu.utp.chipzone.dto;

import java.util.List;

/** Resumen de lectura del catálogo: sin entidades JPA ni datos sensibles. */
public record ResumenProductosDto(long total, List<CategoriaConteoDto> porCategoria) {}
