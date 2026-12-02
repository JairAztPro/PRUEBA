package pe.edu.utp.techlab.dto;
import java.util.List;
public record CourseSummaryDto(long totalCursos, List<CategoryCount> porCategoria) {
    public record CategoryCount(String categoria, long cantidad) {}
}
