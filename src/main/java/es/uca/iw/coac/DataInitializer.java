package es.uca.iw.coac;

import es.uca.iw.coac.domain.*;
import es.uca.iw.coac.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UsuarioRepository usuarioRepo,
                                   EdicionRepository edicionRepo,
                                   AgrupacionRepository agrupacionRepo,
                                   ComponenteRepository componenteRepo,
                                   SesionRepository sesionRepo,
                                   ActuacionRepository actuacionRepo,
                                   PuntuacionRepository puntuacionRepo,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            // Evitar duplicar datos si ya existen en el archivo H2
            if (usuarioRepo.count() > 0) {
                return;
            }

            // 1. Usuarios de prueba con contraseñas encriptadas (BCrypt)
            usuarioRepo.save(new Usuario("admin", passwordEncoder.encode("admin"), "Administrador COAC", Rol.ADMIN));
            Usuario jurado = usuarioRepo.save(new Usuario("jurado", passwordEncoder.encode("jurado"), "Vocal de Jurado", Rol.JURADO));
            usuarioRepo.save(new Usuario("agrupacion", passwordEncoder.encode("agrupacion"), "Representante Agrupación", Rol.AGRUPACION));

            // 2. Ediciones
            edicionRepo.save(new Edicion(
                    2026, "COAC 2026",
                    LocalDate.of(2025, 11, 1), LocalDate.of(2025, 12, 15),
                    EstadoEdicion.CERRADA
            ));
            Edicion ed2027 = edicionRepo.save(new Edicion(
                    2027, "COAC 2027",
                    LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 15),
                    EstadoEdicion.EN_CURSO
            ));

            // 3. Agrupaciones de ejemplo
            Agrupacion comparsa = agrupacionRepo.save(new Agrupacion(
                    "Los Escribanos", Modalidad.COMPARSA,
                    "Autor Letra 1", "Autor Música 1", "Escribanos antiguos", ed2027
            ));
            Agrupacion chirigota = agrupacionRepo.save(new Agrupacion(
                    "Los que llegan tarde", Modalidad.CHIRIGOTA,
                    "Autor Letra 2", "Autor Música 2", "Despistados", ed2027
            ));

            // 4. Componentes
            componenteRepo.save(new Componente("Juan Pérez", "Director", comparsa));
            componenteRepo.save(new Componente("María López", "Tenor", comparsa));
            componenteRepo.save(new Componente("Carlos Ruiz", "Guitarra", chirigota));

            // 5. Sesión y Actuaciones
            Sesion sesion1 = sesionRepo.save(new Sesion(
                    "1ª Sesión Preliminar", Fase.PRELIMINAR,
                    LocalDate.of(2027, 1, 10), ed2027
            ));

            Actuacion act1 = actuacionRepo.save(new Actuacion(1, sesion1, comparsa));
            actuacionRepo.save(new Actuacion(2, sesion1, chirigota));

            // 6. Puntuación de ejemplo
            puntuacionRepo.save(new Puntuacion(92.5, "Buen repertorio y afinación.", act1, jurado));
        };
    }
}