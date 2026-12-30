package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Edicion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface EdicionRepository extends JpaRepository<Edicion, Long> {
    List<Edicion> findAllByOrderByAnioDesc();
    Optional<Edicion> findByAnio(Integer anio);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Edicion e where e.id = ?1")
    Optional<Edicion> bloquear(Long id);
}
