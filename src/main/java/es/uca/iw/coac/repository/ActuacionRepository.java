package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.domain.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActuacionRepository extends JpaRepository<Actuacion, Long> {
    List<Actuacion> findBySesionOrderByOrdenAsc(Sesion sesion);
}