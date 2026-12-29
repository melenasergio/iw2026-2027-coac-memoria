package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.Edicion;
import es.uca.iw.coac.domain.Sesion;
import es.uca.iw.coac.repository.SesionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SesionService {

    private final SesionRepository sesionRepository;

    public SesionService(SesionRepository sesionRepository) {
        this.sesionRepository = sesionRepository;
    }

    public List<Sesion> findAll() {
        return sesionRepository.findAll();
    }

    public List<Sesion> findByEdicion(Edicion edicion) {
        return sesionRepository.findByEdicion(edicion);
    }

    public Sesion save(Sesion sesion) {
        return sesionRepository.save(sesion);
    }

    public void delete(Sesion sesion) {
        sesionRepository.delete(sesion);
    }
}