package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface PuntuacionRepository extends JpaRepository<Puntuacion, Long> {
    Optional<Puntuacion> findByActuacionIdAndJuradoUsername(Long id, String username);
    @Query("select count(distinct p.actuacion.id) from Puntuacion p where p.actuacion.sesion.id = :sesion")
    long actuacionesPuntuadas(Long sesion);
    boolean existsByActuacionSesionId(Long id);

    interface Resultado {
        Long getGrupoId();
        String getNombre();
        Categoria getCategoria();
        Modalidad getModalidad();
        long getJurados();
        double getMedia();
    }

    @Query("""
        select g.id as grupoId, g.nombre as nombre, g.categoria as categoria, g.modalidad as modalidad,
               count(distinct p.jurado.id) as jurados, avg(p.puntos) as media
        from Puntuacion p join p.actuacion a join a.sesion s join a.agrupacion g
        where s.publicada = true and s.edicion.id = :edicion and s.fase = :fase
          and (:categoria is null or g.categoria = :categoria)
          and (:modalidad is null or g.modalidad = :modalidad)
        group by g.id, g.nombre, g.categoria, g.modalidad
        order by avg(p.puntos) desc, g.nombre asc, g.id asc
        """)
    List<Resultado> clasificacion(Long edicion, Fase fase, Categoria categoria, Modalidad modalidad);

    interface Media {
        Long getActuacionId();
        Double getPuntos();
    }

    @Query("""
        select p.actuacion.id as actuacionId, avg(p.puntos) as puntos from Puntuacion p
        where p.actuacion.sesion.edicion.id = ?1 and p.actuacion.sesion.publicada = true
        group by p.actuacion.id
        """)
    List<Media> mediasPublicadas(Long edicion);
}
