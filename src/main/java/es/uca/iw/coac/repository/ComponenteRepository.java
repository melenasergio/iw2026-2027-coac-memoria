package es.uca.iw.coac.repository;

import es.uca.iw.coac.domain.Agrupacion;
import es.uca.iw.coac.domain.Componente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComponenteRepository extends JpaRepository<Componente, Long> {
    List<Componente> findByAgrupacionOrderByIdAsc(Agrupacion agrupacion);
}