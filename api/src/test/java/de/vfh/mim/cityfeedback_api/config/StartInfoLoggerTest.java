package de.vfh.mim.cityfeedback_api.config;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.env.MockEnvironment;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StartInfoLogger: Swagger-Adresse im Log")
class StartInfoLoggerTest {

    private Logger logger;
    private ListAppender<ILoggingEvent> log;

    @BeforeEach
    void logMitschneiden() {
        logger = (Logger) LoggerFactory.getLogger(StartInfoLogger.class);
        log = new ListAppender<>();
        log.start();
        logger.addAppender(log);
    }

    @AfterEach
    void logLoesen() {
        logger.detachAppender(log);
    }

    private List<String> ausgaben() {
        return log.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    @Test
    @DisplayName("gibt Swagger UI und OpenAPI mit vollständiger Adresse aus")
    void standard() {
        MockEnvironment env = new MockEnvironment()
                .withProperty("local.server.port", "8080")
                .withProperty("springdoc.swagger-ui.path", "/swagger-ui.html")
                .withProperty("springdoc.api-docs.path", "/v3/api-docs");

        new StartInfoLogger(env).zeigeAdressen();

        assertEquals(List.of(
                "Swagger UI:     http://localhost:8080/swagger-ui.html",
                "OpenAPI (JSON): http://localhost:8080/v3/api-docs"), ausgaben());
    }

    @Test
    @DisplayName("berücksichtigt Port, Context-Path, Host und HTTPS")
    void angepassteKonfiguration() {
        MockEnvironment env = new MockEnvironment()
                .withProperty("local.server.port", "9090")
                .withProperty("server.servlet.context-path", "/cityfeedback/")
                .withProperty("server.address", "0.0.0.0")
                .withProperty("server.ssl.enabled", "true")
                .withProperty("springdoc.swagger-ui.path", "docs");

        new StartInfoLogger(env).zeigeAdressen();

        assertEquals("Swagger UI:     https://0.0.0.0:9090/cityfeedback/docs", ausgaben().getFirst());
    }

    @Test
    @DisplayName("nutzt die Standardpfade, wenn nichts konfiguriert ist")
    void standardpfade() {
        new StartInfoLogger(new MockEnvironment().withProperty("local.server.port", "8080")).zeigeAdressen();

        assertEquals(List.of(
                "Swagger UI:     http://localhost:8080/swagger-ui.html",
                "OpenAPI (JSON): http://localhost:8080/v3/api-docs"), ausgaben());
    }

    @Test
    @DisplayName("ohne laufenden Webserver wird nichts ausgegeben")
    void ohneWebserver() {
        new StartInfoLogger(new MockEnvironment()).zeigeAdressen();

        assertTrue(ausgaben().isEmpty());
        assertEquals(Optional.empty(), StartInfoLogger.basisUrl(new MockEnvironment()));
    }

    @Test
    @DisplayName("pfad ergänzt fehlenden Schrägstrich und lässt leere Pfade leer")
    void pfad() {
        assertEquals("/docs", StartInfoLogger.pfad("docs"));
        assertEquals("/docs", StartInfoLogger.pfad("/docs"));
        assertEquals("", StartInfoLogger.pfad(""));
        assertEquals("", StartInfoLogger.pfad(null));
    }
}
