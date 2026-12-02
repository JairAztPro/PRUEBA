package pe.edu.utp.techlab.controller;
import java.math.BigDecimal; import java.net.URI; import java.util.List;
import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*; import org.springframework.http.ResponseEntity;
import pe.edu.utp.techlab.dto.*; import pe.edu.utp.techlab.service.CourseService; import pe.edu.utp.techlab.exception.CourseNotFoundException;
@RestController @RequestMapping("/api/courses")
public class GuideCourseApi {
 private final CourseService service; public GuideCourseApi(CourseService service){this.service=service;}
 public record Input(@NotBlank @Size(max=120) String name,@NotNull @DecimalMin("0.00") @Digits(integer=6,fraction=2) BigDecimal price,@NotNull @Positive Long categoryId){}
 public record View(long id,String name,BigDecimal price,long categoryId,String categoryName){}
 private View view(CourseDto c){return new View(c.id(),c.titulo(),c.price(),c.categoriaId(),c.categoriaNombre());}
 private CourseInputDto input(Input i,int hours){var d=new CourseInputDto(i.name(),hours,i.categoryId());d.setPrice(i.price());return d;}
 @GetMapping public List<View> list(){return service.buscar("").stream().map(this::view).toList();}
 @GetMapping("/{id}") public View get(@PathVariable long id){return view(service.buscarPorId(id).orElseThrow(()->new CourseNotFoundException(id)));}
 @PostMapping public ResponseEntity<View> create(@Valid @RequestBody Input i){var c=view(service.crear(input(i,1)));return ResponseEntity.created(URI.create("/api/courses/"+c.id())).body(c);}
 @PutMapping("/{id}") public View update(@PathVariable long id,@Valid @RequestBody Input i){var old=service.buscarPorId(id).orElseThrow(()->new CourseNotFoundException(id));return view(service.actualizar(id,input(i,old.horas())));}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id){service.eliminar(id);return ResponseEntity.noContent().build();}
}
