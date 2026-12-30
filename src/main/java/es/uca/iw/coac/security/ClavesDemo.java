package es.uca.iw.coac.security;

import es.uca.iw.coac.domain.Rol;
import org.springframework.core.env.Environment;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.util.*;

public final class ClavesDemo {
    private ClavesDemo() {}

    // Solo se llama para una base sin usuarios. Nunca se regeneran las claves de cuentas existentes.
    public static Map<Rol, String> iniciales(Environment config, Path fichero) throws IOException {
        Map<Rol, String> claves = new EnumMap<>(Rol.class);
        for (Rol rol : Rol.values()) {
            String clave = config.getProperty(propiedad(rol));
            if (clave != null) claves.put(rol, clave);
        }
        if (claves.isEmpty()) {
            SecureRandom aleatorio = new SecureRandom();
            List<String> lineas = new ArrayList<>();
            for (Rol rol : Rol.values()) {
                byte[] bytes = new byte[18];
                aleatorio.nextBytes(bytes);
                String clave = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                claves.put(rol, clave);
                lineas.add(propiedad(rol) + "=" + clave);
            }
            Files.createDirectories(fichero.getParent());
            if (Files.getFileStore(fichero.getParent()).supportsFileAttributeView("posix")) {
                Files.createFile(fichero, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
            } else {
                Files.createFile(fichero);
            }
            Files.write(fichero, lineas, StandardOpenOption.WRITE);
            System.out.println("Cuentas de prueba creadas. Consulta el fichero privado/acceso.properties y no lo compartas en Git.");
        }
        if (claves.size() != Rol.values().length || new HashSet<>(claves.values()).size() != claves.size()
                || claves.values().stream().anyMatch(c -> !c.matches("[!-~]{12,72}"))) {
            throw new IllegalStateException("Configura tres claves distintas de 12 a 72 caracteres ASCII "
                    + "sin espacios en privado/acceso.properties o en COAC_ADMIN, COAC_JURADO y COAC_AGRUPACION.");
        }
        return claves;
    }

    private static String propiedad(Rol rol) {
        return "coac." + rol.name().toLowerCase(Locale.ROOT);
    }
}
