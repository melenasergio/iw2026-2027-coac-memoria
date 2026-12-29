package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SesionRepository extends JpaRepository<Sesion, Long> {
    List<Sesion> findByEdicion(Edicion edicion);
}