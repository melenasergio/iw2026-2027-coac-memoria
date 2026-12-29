package es.uca.iw.coac.service;

import es.uca.iw.coac.domain.Actuacion;
import es.uca.iw.coac.domain.Sesion;
import es.uca.iw.coac.repository.ActuacionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActuacionService {

    private final ActuacionRepository actuacionRepository;

    public ActuacionService(ActuacionRepository actuacionRepository) {
        this.actuacionRepository = actuacionRepository;
    }

    public List<Actuacion> findAll() {
        return actuacionRepository.findAll();
    }

    public List<Actuacion> findBySesion(Sesion sesion) {
        return actuacionRepository.findBySesionOrderByOrdenAsc(sesion);
    }

    public Actuacion save(Actuacion actuacion) {
        return actuacionRepository.save(actuacion);
    }

    public void delete(Actuacion actuacion) {
        actuacionRepository.delete(actuacion);
    }
}