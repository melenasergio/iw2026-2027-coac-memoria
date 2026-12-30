package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface AgrupacionRepository extends JpaRepository<Agrupacion, Long> {
    @EntityGraph(attributePaths = "edicion")
    List<Agrupacion> findAllByOrderByEdicionAnioDescNombreAsc();
    List<Agrupacion> findByEdicionIdOrderByNombre(Long edicion);
    List<Agrupacion> findByRepresentanteOrderByEdicionAnioDesc(String usuario);
    Optional<Agrupacion> findByEdicionIdAndNombreIgnoreCase(Long edicion, String nombre);
    Optional<Agrupacion> findByEdicionIdAndRepresentante(Long edicion, String usuario);
    boolean existsByEdicionId(Long id);
    @Query("select a.edicion.id from Agrupacion a where a.id = ?1")
    Long edicionDe(Long id);

    @EntityGraph(attributePaths = "edicion")
    @Query("""
        select a from Agrupacion a where a.edicion.estado = :estado
          and (:anio is null or a.edicion.anio = :anio)
          and (:categoria is null or a.categoria = :categoria)
          and (:modalidad is null or a.modalidad = :modalidad)
          and (locate(lower(:texto),lower(a.nombre)) > 0
            or locate(lower(:texto),lower(a.autorLetra)) > 0
            or locate(lower(:texto),lower(a.autorMusica)) > 0)
          and (:premio = '' or locate(lower(:premio),lower(a.premio)) > 0)
        order by a.edicion.anio desc, a.nombre, a.id
        """)
    Page<Agrupacion> buscar(EstadoEdicion estado, Integer anio, Categoria categoria, Modalidad modalidad,
                            String texto, String premio, Pageable pagina);
}
