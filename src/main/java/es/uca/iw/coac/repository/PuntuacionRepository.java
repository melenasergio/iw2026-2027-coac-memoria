package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.domain.Puntuacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PuntuacionRepository extends JpaRepository<Puntuacion, Long> {
    List<Puntuacion> findByActuacion(Actuacion actuacion);
}