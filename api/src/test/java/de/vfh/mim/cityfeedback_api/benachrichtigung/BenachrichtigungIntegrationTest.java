package de.vfh.mim.cityfeedback_api.benachrichtigung;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import de.vfh.mim.cityfeedback_api.benachrichtigung.application.policy.BenachrichtigungPolicy;
import de.vfh.mim.cityfeedback_api.benachrichtigung.application.service.BenachrichtigungService;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.logging.BenachrichtigungLoggingAspect;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.AendereMeldungStatusCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.FuegeKommentarHinzuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.ReicheMeldungEinCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.WeiseBearbeiterZuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.service.MeldungService;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integrationstest des gesamten Ablaufs über Kontextgrenzen:
 * MeldungService → Domain Event → (nach Commit) BenachrichtigungPolicy → Datenbank, inkl. Logging-Aspekt.
 * <p>
 * Bewusst <b>ohne</b> {@code @Transactional}: Die Policy reagiert erst nach dem Commit,
 * deshalb müssen die Transaktionen wirklich abgeschlossen werden. Die angelegten Daten
 * werden danach wieder gelöscht.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Benachrichtigung: Ablauf von der Meldung bis zur Benachrichtigung")
class BenachrichtigungIntegrationTest {

    private static final UUID BEARBEITER = UUID.fromString("00000000-0000-0000-0000-0000000000b1");
    private static final UUID STADT = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Autowired
    private MeldungService meldungService;

    @Autowired
    private BenachrichtigungService benachrichtigungService;

    @Autowired
    private BenachrichtigungPolicy policy;

    @Autowired
    private JdbcTemplate jdbc;

    private final UUID melder = UUID.randomUUID();
    private Logger logger;
    private ListAppender<ILoggingEvent> log;

    @BeforeEach
    void logMitschneiden() {
        jdbc.update("INSERT INTO stadt (id, name) VALUES (?, ?)", STADT, "Teststadt");
        logger = (Logger) LoggerFactory.getLogger(BenachrichtigungLoggingAspect.class);
        log = new ListAppender<>();
        log.start();
        logger.addAppender(log);
    }

    @AfterEach
    void aufraeumen() {
        logger.detachAppender(log);
        jdbc.update("DELETE FROM benachrichtigung WHERE empfaenger_id = ?", melder);
        jdbc.update("DELETE FROM meldung WHERE melder_id = ?", melder);
        jdbc.update("DELETE FROM stadt WHERE id = ?", STADT);
    }

    private Meldung einreichen() {
        return meldungService.reicheMeldungEin(new ReicheMeldungEinCommand(
                melder, STADT, Kategorie.VERKEHR, "Schlagloch", "Vor der Schule"));
    }

    private Set<BenachrichtigungsArt> arten() {
        return benachrichtigungService.benachrichtigungenFuer(melder).stream()
                .map(Benachrichtigung::getArt)
                .collect(Collectors.toSet());
    }

    @Test
    @DisplayName("Einreichen erzeugt eine Eingangsbestätigung für den Melder")
    void eingangsbestaetigung() {
        Meldung meldung = einreichen();

        List<Benachrichtigung> liste = benachrichtigungService.benachrichtigungenFuer(melder);
        assertEquals(1, liste.size());
        assertEquals(BenachrichtigungsArt.MELDUNG_EINGEREICHT, liste.getFirst().getArt());
        assertEquals(meldung.getId().value(), liste.getFirst().getMeldungId());
        assertFalse(liste.getFirst().istGelesen());
    }

    @Test
    @DisplayName("der ganze Workflow erzeugt vier Benachrichtigungen")
    void workflow() {
        UUID id = einreichen().getId().value();
        meldungService.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(id, BEARBEITER));
        meldungService.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(id, BEARBEITER, "Auftrag erteilt", "Bauhof informiert"));
        meldungService.aendereStatus(new AendereMeldungStatusCommand(id, Status.ERLEDIGT));

        List<Benachrichtigung> liste = benachrichtigungService.benachrichtigungenFuer(melder);
        assertEquals(4, liste.size());
        assertEquals(Set.of(BenachrichtigungsArt.MELDUNG_EINGEREICHT, BenachrichtigungsArt.STATUS_GEAENDERT,
                BenachrichtigungsArt.KOMMENTAR_HINZUGEFUEGT), arten());
        assertEquals(4, benachrichtigungService.anzahlUngelesen(melder));
    }

    @Test
    @DisplayName("eine abgelehnte Meldung informiert den Melder über den Status abgelehnt")
    void workflowAbgelehnt() {
        UUID id = einreichen().getId().value();
        meldungService.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(id, BEARBEITER));
        meldungService.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(id, BEARBEITER, "Nicht zuständig", "Privatgrundstück"));
        meldungService.aendereStatus(new AendereMeldungStatusCommand(id, Status.ABGELEHNT));

        List<Benachrichtigung> liste = benachrichtigungService.benachrichtigungenFuer(melder);
        assertEquals(4, liste.size());
        List<Benachrichtigung> ablehnungen = liste.stream()
                .filter(b -> b.getNachricht().betreff().equals("Neuer Status: abgelehnt"))
                .toList();
        assertEquals(1, ablehnungen.size());
        assertEquals(BenachrichtigungsArt.STATUS_GEAENDERT, ablehnungen.getFirst().getArt());
        assertEquals(id, ablehnungen.getFirst().getMeldungId());
        assertFalse(ablehnungen.getFirst().istGelesen());
    }

    @Test
    @DisplayName("ein fehlgeschlagener Statuswechsel erzeugt keine Benachrichtigung")
    void fehlerOhneBenachrichtigung() {
        UUID id = einreichen().getId().value();

        assertThrows(IllegalStateException.class,
                () -> meldungService.aendereStatus(new AendereMeldungStatusCommand(id, Status.ERLEDIGT)));

        assertEquals(1, benachrichtigungService.benachrichtigungenFuer(melder).size());
    }

    @Test
    @DisplayName("als gelesen markieren wird gespeichert")
    void gelesen() {
        einreichen();
        UUID id = benachrichtigungService.benachrichtigungenFuer(melder).getFirst().getId().value();

        benachrichtigungService.markiereAlsGelesen(id);

        assertEquals(0, benachrichtigungService.anzahlUngelesen(melder));
    }

    @Test
    @DisplayName("der Logging-Aspekt ist im Spring-Kontext aktiv (Policy ist ein AOP-Proxy und protokolliert)")
    void aspektAktiv() {
        einreichen();

        assertTrue(AopUtils.isAopProxy(policy));
        List<String> meldungen = log.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        assertTrue(meldungen.stream().anyMatch(m -> m.startsWith("Aufruf: BenachrichtigungPolicy.beiMeldungEingereicht(")),
                () -> "Log: " + meldungen);
        assertTrue(meldungen.stream().anyMatch(m -> m.startsWith("Benachrichtigung erstellt: Ereignis MeldungEingereicht")),
                () -> "Log: " + meldungen);
    }
}
