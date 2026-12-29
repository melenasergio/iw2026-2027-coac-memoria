package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Agrupacion;
import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.Modalidad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AgrupacionRepository extends JpaRepository<Agrupacion, Long> {
    List<Agrupacion> findByEdicion(Edicion edicion);
    List<Agrupacion> findByModalidad(Modalidad modalidad);
}