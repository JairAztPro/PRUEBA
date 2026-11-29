package pe.edu.utp.techlab.dto;

import java.util.List;

/** Resumen del catálogo para la API: total de cursos y cantidad por categoría. */
public record CourseSummaryDto(long totalCursos, List<CategoryCountDto> porCategoria) {}
