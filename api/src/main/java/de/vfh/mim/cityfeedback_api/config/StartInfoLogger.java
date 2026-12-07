package de.vfh.mim.cityfeedback_api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Schreibt nach dem Start die vollständigen Adressen der API-Dokumentation ins Log,
 * z. B. {@code Swagger UI: http://localhost:8080/swagger-ui.html}.
 * <p>
 * Port, Context-Path und Swagger-Pfad werden aus der laufenden Konfiguration gelesen,
 * stimmen also auch bei geändertem Port ({@code server.port}). Läuft kein Webserver
 * (z. B. in Tests), wird nichts ausgegeben.
 */
@Component
public class StartInfoLogger {

    private static final Logger LOG = LoggerFactory.getLogger(StartInfoLogger.class);

    private final Environment environment;

    public StartInfoLogger(Environment environment) {
        this.environment = environment;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void zeigeAdressen() {
        basisUrl(environment).ifPresent(basis -> {
            LOG.info("Swagger UI:     {}{}", basis, pfad(environment.getProperty("springdoc.swagger-ui.path", "/swagger-ui.html")));
            LOG.info("OpenAPI (JSON): {}{}", basis, pfad(environment.getProperty("springdoc.api-docs.path", "/v3/api-docs")));
        });
    }

    /**
     * Basisadresse der laufenden Anwendung, z. B. {@code http://localhost:8080/api-kontext}.
     * Leer, wenn kein Webserver läuft (Spring setzt {@code local.server.port} erst beim Start des Servers).
     */
    static Optional<String> basisUrl(Environment env) {
        String port = env.getProperty("local.server.port");
        if (port == null) {
            return Optional.empty();
        }
        String protokoll = env.getProperty("server.ssl.enabled", Boolean.class, false) ? "https" : "http";
        String host = env.getProperty("server.address", "localhost");
        String kontextPfad = env.getProperty("server.servlet.context-path", "");
        return Optional.of(protokoll + "://" + host + ":" + port + ohneSchraegstrichAmEnde(pfad(kontextPfad)));
    }

    /** Stellt sicher, dass ein Pfad mit "/" beginnt (leere Pfade bleiben leer). */
    static String pfad(String pfad) {
        if (pfad == null || pfad.isBlank()) {
            return "";
        }
        return pfad.startsWith("/") ? pfad : "/" + pfad;
    }

    private static String ohneSchraegstrichAmEnde(String pfad) {
        return pfad.endsWith("/") ? pfad.substring(0, pfad.length() - 1) : pfad;
    }
}
