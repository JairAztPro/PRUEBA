package pe.edu.utp.techlab.dto;
public record CourseDto(long id,String titulo,int horas,long categoriaId,String categoriaNombre,java.math.BigDecimal price) {
 public CourseDto(long id,String titulo,int horas,long categoriaId,String categoriaNombre){this(id,titulo,horas,categoriaId,categoriaNombre,new java.math.BigDecimal("0.00"));}
 public CourseDto(long id,String titulo,int horas,String categoriaNombre){this(id,titulo,horas,0L,categoriaNombre);}
 public String categoria(){return categoriaNombre;}
}
