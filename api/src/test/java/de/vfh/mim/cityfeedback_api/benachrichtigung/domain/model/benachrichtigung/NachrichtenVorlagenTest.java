package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("NachrichtenVorlagen")
class NachrichtenVorlagenTest {

    @Test
    @DisplayName("Eingangsbestätigung nennt den Betreff der Meldung")
    void eingereicht() {
        Nachricht n = NachrichtenVorlagen.eingereicht("Schlagloch");

        assertEquals("Ihre Meldung ist eingegangen", n.betreff());
        assertTrue(n.text().contains("„Schlagloch“"));
    }

    @Test
    @DisplayName("Statuswechsel nennt den neuen Status lesbar")
    void statusGeaendert() {
        Nachricht n = NachrichtenVorlagen.statusGeaendert("Schlagloch", "IN_BEARBEITUNG");

        assertEquals("Neuer Status: in Bearbeitung", n.betreff());
        assertTrue(n.text().contains("„Schlagloch“"));
        assertTrue(n.text().endsWith("in Bearbeitung."));
    }

    @Test
    @DisplayName("Kommentar nennt Meldung und Kommentar-Betreff")
    void kommentiert() {
        Nachricht n = NachrichtenVorlagen.kommentiert("Schlagloch", "Auftrag erteilt");

        assertEquals("Neuer Kommentar zu Ihrer Meldung", n.betreff());
        assertTrue(n.text().contains("„Schlagloch“"));
        assertTrue(n.text().contains("„Auftrag erteilt“"));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "EINGEREICHT, eingereicht",
        "IN_BEARBEITUNG, in Bearbeitung",
        "KOMMENTIERT, kommentiert",
        "ERLEDIGT, erledigt",
        "ABGELEHNT, abgelehnt",
        "UNBEKANNT, UNBEKANNT"
    })
    @DisplayName("übersetzt die Statusnamen, unbekannte bleiben unverändert")
    void statusText(String status, String erwartet) {
        assertEquals(erwartet, NachrichtenVorlagen.statusText(status));
    }
}
