package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.repository.EdicionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EdicionService {

    private final EdicionRepository edicionRepository;

    public EdicionService(EdicionRepository edicionRepository) {
        this.edicionRepository = edicionRepository;
    }

    public List<Edicion> findAll() {
        return edicionRepository.findAll();
    }

    public Optional<Edicion> findByAnio(Integer anio) {
        return edicionRepository.findByAnio(anio);
    }

    public Edicion save(Edicion edicion) {
        return edicionRepository.save(edicion);
    }

    public void delete(Edicion edicion) {
        edicionRepository.delete(edicion);
    }
}