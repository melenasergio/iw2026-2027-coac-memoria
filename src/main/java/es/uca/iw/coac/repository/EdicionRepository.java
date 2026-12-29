package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Edicion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EdicionRepository extends JpaRepository<Edicion, Long> {
    Optional<Edicion> findByAnio(Integer anio);
}