package pe.edu.utp.chipzone.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.utp.chipzone.dto.CategoriaConteoDto;
import pe.edu.utp.chipzone.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @EntityGraph(attributePaths = "categoria")
    @Query("""
            select p from Producto p join p.categoria c
            where (:q = '' or lower(p.nombre) like concat('%', :q, '%')
                           or lower(p.marca) like concat('%', :q, '%'))
              and (:categoria = '' or lower(c.nombre) = :categoria)
            order by p.id
            """)
    List<Producto> buscar(@Param("q") String q, @Param("categoria") String categoria);

    @EntityGraph(attributePaths = "categoria")
    List<Producto> findByCategoria_NombreIgnoreCaseOrderByIdAsc(String nombre);

    @Query("select p from Producto p join fetch p.categoria where p.id = :id")
    Optional<Producto> buscarConCategoria(@Param("id") Long id);

    /** Cantidad de productos por categoría, calculada en la base (una sola consulta). */
    @Query("""
            select new pe.edu.utp.chipzone.dto.CategoriaConteoDto(c.nombre, count(p))
            from Producto p join p.categoria c
            group by c.nombre
            order by c.nombre
            """)
    List<CategoriaConteoDto> contarPorCategoria();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}