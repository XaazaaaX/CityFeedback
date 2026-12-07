package de.vfh.mim.cityfeedback_api.benachrichtigung.application.policy;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.testsupport.BenachrichtigungRepositoryImSpeicher;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEingereicht;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungKommentiert;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungStatusGeaendert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BenachrichtigungPolicy (Unit, Repository im Speicher)")
class BenachrichtigungPolicyTest {

    private static final UUID MELDUNG = UUID.fromString("00000000-0000-0000-0000-000000000010");
    private static final UUID BUERGER = UUID.fromString("00000000-0000-0000-0000-000000000020");
    private static final UUID BEARBEITER = UUID.fromString("00000000-0000-0000-0000-000000000030");
    private static final LocalDateTime ZEIT = LocalDateTime.of(2026, 12, 1, 10, 0);

    private BenachrichtigungRepositoryImSpeicher repository;
    private BenachrichtigungPolicy policy;

    @BeforeEach
    void setUp() {
        repository = new BenachrichtigungRepositoryImSpeicher();
        policy = new BenachrichtigungPolicy(repository);
    }

    private Benachrichtigung einzige() {
        assertEquals(1, repository.alle().size());
        return repository.alle().getFirst();
    }

    @Test
    @DisplayName("MeldungEingereicht -> Eingangsbestätigung an den Melder")
    void eingereicht() {
        policy.beiMeldungEingereicht(new MeldungEingereicht(MELDUNG, BUERGER, "Schlagloch", "VERKEHR", ZEIT));

        Benachrichtigung b = einzige();
        assertEquals(BUERGER, b.getEmpfaengerId());
        assertEquals(MELDUNG, b.getMeldungId());
        assertEquals(BenachrichtigungsArt.MELDUNG_EINGEREICHT, b.getArt());
        assertEquals(ZEIT, b.getErstelltAm());
        assertFalse(b.istGelesen());
        assertTrue(b.getNachricht().text().contains("Schlagloch"));
    }

    @Test
    @DisplayName("MeldungStatusGeaendert -> Statusnachricht mit neuem Status")
    void statusGeaendert() {
        policy.beiStatusGeaendert(new MeldungStatusGeaendert(MELDUNG, BUERGER, "Schlagloch", "KOMMENTIERT", "ERLEDIGT", ZEIT));

        Benachrichtigung b = einzige();
        assertEquals(BenachrichtigungsArt.STATUS_GEAENDERT, b.getArt());
        assertEquals("Neuer Status: erledigt", b.getNachricht().betreff());
    }

    @Test
    @DisplayName("MeldungKommentiert -> Kommentarnachricht")
    void kommentiert() {
        policy.beiKommentarHinzugefuegt(new MeldungKommentiert(MELDUNG, BUERGER, "Schlagloch", "Auftrag erteilt", BEARBEITER, ZEIT));

        Benachrichtigung b = einzige();
        assertEquals(BenachrichtigungsArt.KOMMENTAR_HINZUGEFUEGT, b.getArt());
        assertTrue(b.getNachricht().text().contains("Auftrag erteilt"));
    }

    @Test
    @DisplayName("jedes Ereignis erzeugt eine eigene Benachrichtigung")
    void mehrereEreignisse() {
        policy.beiMeldungEingereicht(new MeldungEingereicht(MELDUNG, BUERGER, "Schlagloch", "VERKEHR", ZEIT));
        policy.beiStatusGeaendert(new MeldungStatusGeaendert(MELDUNG, BUERGER, "Schlagloch", "EINGEREICHT", "IN_BEARBEITUNG",
                ZEIT.plusMinutes(5)));

        assertEquals(2, repository.findByEmpfaengerId(BUERGER).size());
        assertEquals(BenachrichtigungsArt.STATUS_GEAENDERT, repository.findByEmpfaengerId(BUERGER).getFirst().getArt());
    }
}
