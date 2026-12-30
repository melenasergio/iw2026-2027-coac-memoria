package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Sesion;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface SesionRepository extends JpaRepository<Sesion, Long> {
    @EntityGraph(attributePaths = "edicion")
    List<Sesion> findAllByOrderByFechaAscHoraAscIdAsc();
    List<Sesion> findByEdicionIdOrderByFechaAscHoraAscIdAsc(Long id);
    boolean existsByEdicionId(Long id);
    @Query("select s.edicion.id from Sesion s where s.id = ?1")
    Long edicionDe(Long id);
}
