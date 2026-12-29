package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.Agrupacion;
import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.Modalidad;
import es.uca.iw.coac.repository.AgrupacionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgrupacionService {

    private final AgrupacionRepository agrupacionRepository;

    public AgrupacionService(AgrupacionRepository agrupacionRepository) {
        this.agrupacionRepository = agrupacionRepository;
    }

    public List<Agrupacion> findAll() {
        return agrupacionRepository.findAll();
    }

    public List<Agrupacion> findByEdicion(Edicion edicion) {
        return agrupacionRepository.findByEdicion(edicion);
    }

    public List<Agrupacion> findByModalidad(Modalidad modalidad) {
        return agrupacionRepository.findByModalidad(modalidad);
    }

    public Agrupacion save(Agrupacion agrupacion) {
        return agrupacionRepository.save(agrupacion);
    }

    public void delete(Agrupacion agrupacion) {
        agrupacionRepository.delete(agrupacion);
    }
}