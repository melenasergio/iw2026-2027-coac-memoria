package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.domain.Puntuacion;
import es.uca.iw.coac.repository.PuntuacionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PuntuacionService {

    private final PuntuacionRepository puntuacionRepository;

    public PuntuacionService(PuntuacionRepository puntuacionRepository) {
        this.puntuacionRepository = puntuacionRepository;
    }

    public List<Puntuacion> findAll() {
        return puntuacionRepository.findAll();
    }

    public List<Puntuacion> findByActuacion(Actuacion actuacion) {
        return puntuacionRepository.findByActuacion(actuacion);
    }

    public Puntuacion save(Puntuacion puntuacion) {
        return puntuacionRepository.save(puntuacion);
    }

    public void delete(Puntuacion puntuacion) {
        puntuacionRepository.delete(puntuacion);
    }
}