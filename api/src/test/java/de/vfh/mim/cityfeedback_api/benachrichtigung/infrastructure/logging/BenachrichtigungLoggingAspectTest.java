package de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import de.vfh.mim.cityfeedback_api.benachrichtigung.application.exception.BenachrichtigungNichtGefundenException;
import de.vfh.mim.cityfeedback_api.benachrichtigung.application.policy.BenachrichtigungPolicy;
import de.vfh.mim.cityfeedback_api.benachrichtigung.application.service.BenachrichtigungService;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.testsupport.BenachrichtigungRepositoryImSpeicher;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEingereicht;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Test des Logging-Aspekts ohne Spring-Kontext.
 * <p>
 * Policy und Service werden mit {@link AspectJProxyFactory} in einen Proxy mit dem Aspekt
 * eingepackt (Weaving wie in Spring zur Laufzeit). Die Log-Ausgaben werden mit einem
 * Logback-{@link ListAppender} mitgeschnitten und geprüft.
 */
@DisplayName("BenachrichtigungLoggingAspect (AOP)")
class BenachrichtigungLoggingAspectTest {

    private static final UUID BUERGER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID MELDUNG = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private Logger logger;
    private ListAppender<ILoggingEvent> log;

    @BeforeEach
    void logMitschneiden() {
        logger = (Logger) LoggerFactory.getLogger(BenachrichtigungLoggingAspect.class);
        log = new ListAppender<>();
        log.start();
        logger.addAppender(log);
    }

    @AfterEach
    void logLoesen() {
        logger.detachAppender(log);
    }

    /** Erzeugt einen Proxy um das Ziel, der den Logging-Aspekt ausführt. */
    private static <T> T mitAspekt(T ziel) {
        AspectJProxyFactory factory = new AspectJProxyFactory(ziel);
        factory.setProxyTargetClass(true);
        factory.addAspect(new BenachrichtigungLoggingAspect());
        return factory.getProxy();
    }

    private List<String> meldungen(Level level) {
        return log.list.stream()
                .filter(e -> e.getLevel() == level)
                .map(ILoggingEvent::getFormattedMessage)
                .toList();
    }

    private static MeldungEingereicht event() {
        return new MeldungEingereicht(MELDUNG, BUERGER, "Schlagloch", "VERKEHR", LocalDateTime.now());
    }

    @Test
    @DisplayName("Ereignisverarbeitung: @Before protokolliert den Aufruf, @Around die Dauer")
    void ereignisVerarbeitung() {
        BenachrichtigungRepositoryImSpeicher repository = new BenachrichtigungRepositoryImSpeicher();
        BenachrichtigungPolicy policy = mitAspekt(new BenachrichtigungPolicy(repository));

        policy.beiMeldungEingereicht(event());

        List<String> info = meldungen(Level.INFO);
        assertEquals(2, info.size(), () -> "Log: " + info);
        assertTrue(info.get(0).startsWith("Aufruf: BenachrichtigungPolicy.beiMeldungEingereicht(MeldungEingereicht["));
        assertTrue(info.get(1).matches("Benachrichtigung erstellt: Ereignis MeldungEingereicht verarbeitet in \\d+ ms"));
        assertEquals(1, repository.alle().size(), "Der Aspekt darf die eigentliche Verarbeitung nicht verhindern");
    }

    @Test
    @DisplayName("Abfrage: @Before und @AfterReturning protokollieren Aufruf und Ergebnis (Listen nur mit Größe)")
    void abfrage() {
        BenachrichtigungRepositoryImSpeicher repository = new BenachrichtigungRepositoryImSpeicher();
        mitAspekt(new BenachrichtigungPolicy(repository)).beiMeldungEingereicht(event());
        log.list.clear();
        BenachrichtigungService service = mitAspekt(new BenachrichtigungService(repository));

        List<Benachrichtigung> ergebnis = service.benachrichtigungenFuer(BUERGER);

        assertEquals(1, ergebnis.size());
        assertEquals(List.of(
                "Aufruf: BenachrichtigungService.benachrichtigungenFuer(" + BUERGER + ")",
                "Erfolgreich: BenachrichtigungService.benachrichtigungenFuer -> 1 Einträge"), meldungen(Level.INFO));
    }

    @Test
    @DisplayName("fachlicher Fehler: @AfterThrowing protokolliert eine Warnung, die Exception bleibt erhalten")
    void fachlicherFehler() {
        BenachrichtigungService service = mitAspekt(new BenachrichtigungService(new BenachrichtigungRepositoryImSpeicher()));
        UUID unbekannt = UUID.randomUUID();

        assertThrows(BenachrichtigungNichtGefundenException.class, () -> service.markiereAlsGelesen(unbekannt));

        List<String> warn = meldungen(Level.WARN);
        assertEquals(1, warn.size());
        assertTrue(warn.getFirst().startsWith("Abgelehnt: BenachrichtigungService.markiereAlsGelesen -> "));
        assertTrue(meldungen(Level.ERROR).isEmpty());
    }

    @Test
    @DisplayName("technischer Fehler: @AfterThrowing protokolliert einen Fehler mit Stacktrace")
    void technischerFehler() {
        BenachrichtigungRepositoryImSpeicher kaputt = new BenachrichtigungRepositoryImSpeicher() {
            @Override
            public void save(Benachrichtigung b) {
                throw new IllegalStateException("Datenbank nicht erreichbar");
            }
        };
        BenachrichtigungPolicy policy = mitAspekt(new BenachrichtigungPolicy(kaputt));

        assertThrows(IllegalStateException.class, () -> policy.beiMeldungEingereicht(event()));

        List<ILoggingEvent> fehler = log.list.stream().filter(e -> e.getLevel() == Level.ERROR).toList();
        assertEquals(1, fehler.size());
        assertEquals("Fehler in BenachrichtigungPolicy.beiMeldungEingereicht: Datenbank nicht erreichbar",
                fehler.getFirst().getFormattedMessage());
        assertNotNull(fehler.getFirst().getThrowableProxy(), "Stacktrace soll mitgeloggt werden");
    }

    @Test
    @DisplayName("langsame Ereignisverarbeitung: @Around protokolliert eine Warnung")
    void langsam() {
        BenachrichtigungRepositoryImSpeicher langsamesRepository = new BenachrichtigungRepositoryImSpeicher() {
            @Override
            public void save(Benachrichtigung b) {
                try {
                    Thread.sleep(BenachrichtigungLoggingAspect.LANGSAM_AB_MILLIS + 20);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                super.save(b);
            }
        };
        BenachrichtigungPolicy policy = mitAspekt(new BenachrichtigungPolicy(langsamesRepository));

        policy.beiMeldungEingereicht(event());

        List<String> warn = meldungen(Level.WARN);
        assertEquals(1, warn.size());
        assertTrue(warn.getFirst().startsWith("Langsam: Ereignis MeldungEingereicht in BenachrichtigungPolicy.beiMeldungEingereicht"));
    }

    @Test
    @DisplayName("beschreibe: Listen nur mit Größe, sonst toString")
    void beschreibe() {
        assertEquals("3 Einträge", BenachrichtigungLoggingAspect.beschreibe(List.of(1, 2, 3)));
        assertEquals("42", BenachrichtigungLoggingAspect.beschreibe(42));
        assertEquals("null", BenachrichtigungLoggingAspect.beschreibe(null));
    }
}
