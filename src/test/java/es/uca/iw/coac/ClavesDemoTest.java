package es.uca.iw.coac;

import es.uca.iw.coac.security.ClavesDemo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.env.MockEnvironment;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class ClavesDemoTest {
    @TempDir Path carpeta;

    @Test
    void creaTresClavesDistintasYSinSobrescribir() throws IOException {
        var fichero = carpeta.resolve("privado/acceso.properties");
        var claves = ClavesDemo.iniciales(new MockEnvironment(), fichero);
        assertEquals(3, new HashSet<>(claves.values()).size());
        var original = Files.readString(fichero);
        assertThrows(FileAlreadyExistsException.class, () -> ClavesDemo.iniciales(new MockEnvironment(), fichero));
        assertEquals(original, Files.readString(fichero));
    }

    @Test
    void fallaSiLaConfiguracionEstaIncompleta() {
        var config = new MockEnvironment().withProperty("coac.jurado", java.util.UUID.randomUUID().toString());
        var fichero = carpeta.resolve("privado/acceso.properties");
        assertThrows(IllegalStateException.class, () -> ClavesDemo.iniciales(config, fichero));
        assertFalse(Files.exists(fichero));
    }
}
