package es.uca.iw.coac;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Prueba opcional con una base temporal que sobrevive al reinicio de la aplicación. */
class ConcursoIT {
    @TempDir Path carpeta;
    private final Map<String, String> claves = Map.of(
            "admin", UUID.randomUUID().toString(),
            "jurado", UUID.randomUUID().toString(),
            "agrupacion", UUID.randomUUID().toString());
    private String url;
    private Page pagina;

    @Test
    void desdeLaInscripcionHastaElFalloPublicado() {
        var opciones = new BrowserType.LaunchOptions().setHeadless(true);
        var entorno = new Playwright.CreateOptions();
        String ejecutable = System.getenv("CHROMIUM_BIN");
        if (ejecutable != null && !ejecutable.isBlank()) {
            entorno.setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"));
            opciones.setExecutablePath(Path.of(ejecutable));
        }
        try (Playwright motor = Playwright.create(entorno);
             Browser navegador = motor.chromium().launch(opciones)) {
            try (var aplicacion = inicio()) {
                abrir(navegador, aplicacion);
                consultarCalendarioYClasificacion();
                consultarArchivo();
                inscribirGrupo();
                puntuar();
                publicar();
                pagina.close();
            }
            try (var reinicio = inicio()) {
                abrir(navegador, reinicio);
                comprobarFinal();
                assertFalse(pagina.locator("body").innerText().contains("Comentario de prueba"));
            }
        }
    }

    private ConfigurableApplicationContext inicio() {
        return SpringApplication.run(CoacMemoriaApplication.class,
                "--server.address=127.0.0.1", "--server.port=0",
                "--spring.datasource.url=jdbc:h2:file:" + carpeta.resolve("ensayo"),
                "--spring.jpa.hibernate.ddl-auto=update", "--vaadin.launch-browser=false",
                "--vaadin.devmode.devTools.enabled=false", "--vaadin.copilot.enable=false",
                "--coac.admin=" + claves.get("admin"), "--coac.agrupacion=" + claves.get("agrupacion"),
                "--coac.jurado=" + claves.get("jurado"));
    }

    private void abrir(Browser navegador, ConfigurableApplicationContext app) {
        url = "http://127.0.0.1:" + app.getEnvironment().getRequiredProperty("local.server.port");
        pagina = navegador.newPage(new Browser.NewPageOptions().setLocale("es-ES"));
        ir("/", "Carnaval de Cádiz");
        assertThat(pagina.locator("html")).hasAttribute("lang", "es");
    }

    private void consultarCalendarioYClasificacion() {
        visible("28 agrupaciones · página 1 de 4");
        elegir(1, "Adultos");
        elegir(2, "Comparsa");
        visible("3 agrupaciones · página 1 de 1");
        ir("/calendario", "Calendario oficial");
        boton("Ver orden de actuación de Preliminares · Sesión 1").click();
        visible("Actuaciones visibles · 7 de 7");
        elegir(2, "Juveniles");
        elegir(3, "Chirigota");
        visible("Actuaciones visibles · 1 de 7");
        var filas = pagina.locator("table[aria-label='Orden de actuación'] tbody tr");
        assertThat(filas).hasCount(1);
        assertThat(filas.locator("td").first()).hasText("2");
        assertThat(filas).containsText("Con la mochila a cuestas");
        elegir(3, "Cuarteto");
        visible("No hay actuaciones con estos filtros.");
        boton("Limpiar filtros").click();
        visible("Actuaciones visibles · 7 de 7");
        boton("Cerrar").click();
        ir("/clasificacion", "Clasificación oficial");
        visible("Preliminares · 28 agrupaciones");
        elegir(3, "Cuartos de Final");
        visible("Cuartos de Final · 24 agrupaciones");
        elegir(3, "Semifinales");
        visible("Semifinales · 18 agrupaciones");
        elegir(3, "Gran Final");
        visible("Gran Final · 12 agrupaciones");
        assertThat(pagina.locator("tbody")).not().containsText("Los Escribanos");
        elegir(1, "Adultos");
        elegir(2, "Comparsa");
        visible("Gran Final · 1 agrupación");
        assertThat(pagina.locator("tbody")).containsText("El atlas de la sal");
        elegir(0, "2028");
        visible("Sin resultados publicados para Gran Final con estos filtros.");
        assertThat(pagina.locator("tbody tr")).hasCount(0);
        ir("/", "Carnaval de Cádiz");
    }

    private void consultarArchivo() {
        pagina.locator("vaadin-text-field input").first().fill("escribanos");
        boton("Ver ficha de Los Escribanos").click();
        visible("Juan Pérez · Dirección");
        boton("Cerrar").click();
        ir("/archivo", "Archivo histórico");
        boton("Siguiente").click();
        visible("24 resultados · página 2 de 4");
        pagina.locator("vaadin-text-field input").first().fill("caleta");
        boton("Buscar").click();
        visible("Aires de la Caleta");
        visible("1 resultado · página 1 de 1");
        assertThat(pagina.locator(".tarjeta")).hasCount(1);
        pagina.setViewportSize(390, 844);
        ir("/", "Carnaval de Cádiz");
        assertThat(boton("Acceder")).isInViewport();
        pagina.setViewportSize(1400, 970);
    }

    private void inscribirGrupo() {
        entrar("agrupacion");
        ir("/inscripciones", "Mi inscripción");
        pagina.locator("vaadin-text-field input").first().fill("La bahía de prueba");
        elegir(1, "Coro");
        elegir(2, "Juveniles");
        pagina.locator("vaadin-text-field input").nth(1).fill("San Fernando");
        pagina.locator("vaadin-text-field input").nth(2).fill("Peña La Isla");
        pagina.locator("vaadin-text-area textarea").first().fill("Paz | Voz");
        boton("Guardar").click();
        visible("Inscripción guardada.");
        assertThat(pagina.locator("vaadin-grid")).containsText("La bahía de prueba");
        ir("/", "Carnaval de Cádiz");
        elegir(0, "2028");
        elegir(1, "Juveniles");
        elegir(2, "Coro");
        visible("La bahía de prueba");
        salir();
    }

    private void puntuar() {
        entrar("jurado");
        ir("/puntuaciones", "Mis puntuaciones");
        votar("Los que llegan tarde", "84");
        votar("La marea", "91");
        salir();
    }

    private void votar(String grupo, String puntos) {
        elegir(0, grupo);
        visible("Sin puntuar");
        pagina.locator("vaadin-number-field input").fill(puntos);
        pagina.locator("vaadin-text-area textarea").fill("Comentario de prueba");
        boton("Guardar puntuación").click();
        visible("Voto registrado. Si guardas, se actualizará.");
    }

    private void publicar() {
        entrar("admin");
        ir("/ediciones", "Ediciones");
        ir("/inscripciones", "Inscripciones");
        ir("/usuarios", "Cuentas de usuario");
        ir("/actuaciones", "Orden de actuación");
        elegir(0, "Sesión para sorteo");
        boton("Sortear sesión").click();
        boton("Confirmar").click();
        visible("Programa actualizado.");
        ir("/sesiones", "Sesiones y fallos");
        pagina.locator("vaadin-grid-cell-content").filter(
                new Locator.FilterOptions().setHasText("Final · Segundo pase")).first().click();
        boton("Publicar fallo").click();
        boton("Confirmar").click();
        visible("Fallo publicado.");
        salir();
        comprobarFinal();
    }

    private void comprobarFinal() {
        ir("/clasificacion", "Clasificación oficial");
        elegir(3, "Gran Final");
        visible("Gran Final · 15 agrupaciones");
        var filas = pagina.locator("tbody tr");
        assertThat(filas.filter(new Locator.FilterOptions().setHasText("Los Escribanos"))).containsText("92,50");
        assertThat(filas.filter(new Locator.FilterOptions().setHasText("Los que llegan tarde"))).containsText("84,00");
        assertThat(filas.filter(new Locator.FilterOptions().setHasText("La marea"))).containsText("91,00");
        assertFalse(pagina.locator("body").innerText().contains("Comentario de prueba"));
    }

    private void entrar(String perfil) {
        pagina.navigate(url + "/login");
        pagina.locator("input[name=username]").fill(perfil);
        pagina.locator("input[name=password]").fill(claves.get(perfil));
        boton("Entrar").click();
        boton("Salir").waitFor();
    }

    private void salir() {
        boton("Salir").click();
        boton("Acceder").waitFor();
    }

    private void elegir(int indice, String opcion) {
        pagina.locator("vaadin-combo-box input").nth(indice).click();
        pagina.locator("vaadin-combo-box-item").filter(new Locator.FilterOptions().setHasText(opcion)).first().click();
    }

    private Locator boton(String nombre) {
        return pagina.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(nombre).setExact(true)).first();
    }

    private void visible(String texto) {
        pagina.getByText(texto, new Page.GetByTextOptions().setExact(true)).first().waitFor();
    }

    private void ir(String ruta, String titulo) {
        pagina.navigate(url + ruta);
        pagina.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName(titulo).setExact(true)).first().waitFor();
    }
}
