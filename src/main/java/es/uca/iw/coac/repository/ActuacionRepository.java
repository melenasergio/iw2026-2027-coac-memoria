package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.domain.EstadoEdicion;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface ActuacionRepository extends JpaRepository<Actuacion, Long> {
    @EntityGraph(attributePaths = {"sesion.edicion", "agrupacion.edicion"})
    @Query("""
        select a from Actuacion a join a.sesion s
        where (:sesion is null or s.id = :sesion)
          and (:estado is null or s.edicion.estado = :estado)
          and (:incluirPublicadas = true or s.publicada = false)
        order by s.fecha, s.hora, s.id, a.orden
        """)
    List<Actuacion> programa(Long sesion, EstadoEdicion estado, boolean incluirPublicadas);

    long countBySesionId(Long id);
    @EntityGraph(attributePaths = {"sesion", "agrupacion"})
    List<Actuacion> findBySesionEdicionIdOrderBySesionIdAscOrdenAsc(Long id);
    List<Actuacion> findBySesionIdOrderByOrdenAsc(Long id);
    boolean existsByAgrupacionId(Long id);
    boolean existsBySesionId(Long id);
    boolean existsBySesionIdAndOrden(Long id, int orden);
    boolean existsBySesionIdAndAgrupacionId(Long sesion, Long agrupacion);
    @Query("select a.sesion.id from Actuacion a where a.id = ?1")
    Long sesionDe(Long id);
}
