package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.shared.Id;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Benachrichtigung")
class BenachrichtigungTest {

    private static final UUID BUERGER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID MELDUNG = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final LocalDateTime ZEIT = LocalDateTime.of(2026, 12, 1, 10, 0);
    private static final Nachricht NACHRICHT = Nachricht.of("Betreff", "Text");

    private static Benachrichtigung neue() {
        return Benachrichtigung.erstelle(BUERGER, MELDUNG, BenachrichtigungsArt.STATUS_GEAENDERT, NACHRICHT, ZEIT);
    }

    @Nested
    @DisplayName("erstelle")
    class Erstellen {

        @Test
        @DisplayName("übernimmt alle Werte und ist ungelesen")
        void werte() {
            Benachrichtigung b = neue();

            assertNotNull(b.getId());
            assertEquals(BUERGER, b.getEmpfaengerId());
            assertEquals(MELDUNG, b.getMeldungId());
            assertEquals(BenachrichtigungsArt.STATUS_GEAENDERT, b.getArt());
            assertEquals(NACHRICHT, b.getNachricht());
            assertEquals(ZEIT, b.getErstelltAm());
            assertFalse(b.istGelesen());
        }

        @Test
        @DisplayName("vergibt jeder Benachrichtigung eine eigene Id")
        void eigeneId() {
            assertNotEquals(neue().getId(), neue().getId());
        }

        @Test
        @DisplayName("lehnt fehlende Pflichtwerte ab")
        void pflichtwerte() {
            BenachrichtigungsArt art = BenachrichtigungsArt.STATUS_GEAENDERT;
            assertThrows(NullPointerException.class, () -> Benachrichtigung.erstelle(null, MELDUNG, art, NACHRICHT, ZEIT));
            assertThrows(NullPointerException.class, () -> Benachrichtigung.erstelle(BUERGER, null, art, NACHRICHT, ZEIT));
            assertThrows(NullPointerException.class, () -> Benachrichtigung.erstelle(BUERGER, MELDUNG, null, NACHRICHT, ZEIT));
            assertThrows(NullPointerException.class, () -> Benachrichtigung.erstelle(BUERGER, MELDUNG, art, null, ZEIT));
            assertThrows(NullPointerException.class, () -> Benachrichtigung.erstelle(BUERGER, MELDUNG, art, NACHRICHT, null));
        }
    }

    @Nested
    @DisplayName("markiereAlsGelesen")
    class Gelesen {

        @Test
        @DisplayName("markiert als gelesen")
        void markiert() {
            Benachrichtigung b = neue();

            b.markiereAlsGelesen();

            assertTrue(b.istGelesen());
        }

        @Test
        @DisplayName("mehrfaches Markieren ändert nichts")
        void idempotent() {
            Benachrichtigung b = neue();
            b.markiereAlsGelesen();

            assertDoesNotThrow(b::markiereAlsGelesen);
            assertTrue(b.istGelesen());
        }
    }

    @Nested
    @DisplayName("rekonstruiere, Identität und toString")
    class Sonstiges {

        @Test
        @DisplayName("rekonstruiere übernimmt Id und Gelesen-Status")
        void rekonstruiere() {
            Id id = Id.neu();
            Benachrichtigung b = Benachrichtigung.rekonstruiere(id, BUERGER, MELDUNG,
                    BenachrichtigungsArt.MELDUNG_EINGEREICHT, NACHRICHT, ZEIT, true);

            assertEquals(id, b.getId());
            assertTrue(b.istGelesen());
        }

        @Test
        @DisplayName("Gleichheit nur über die Id")
        void gleichheit() {
            Benachrichtigung a = neue();
            Benachrichtigung gleicheId = Benachrichtigung.rekonstruiere(a.getId(), UUID.randomUUID(), UUID.randomUUID(),
                    BenachrichtigungsArt.KOMMENTAR_HINZUGEFUEGT, Nachricht.of("Anders", "Anders"), ZEIT, true);

            assertEquals(a, gleicheId);
            assertEquals(a.hashCode(), gleicheId.hashCode());
            assertNotEquals(a, neue());
            assertNotEquals(null, a);
        }

        @Test
        @DisplayName("toString enthält keinen Nachrichtentext (Datenschutz im Log)")
        void toStringOhneText() {
            Benachrichtigung b = Benachrichtigung.erstelle(BUERGER, MELDUNG, BenachrichtigungsArt.STATUS_GEAENDERT,
                    Nachricht.of("Betreff", "Geheimer Inhalt"), ZEIT);

            assertFalse(b.toString().contains("Geheimer Inhalt"));
            assertTrue(b.toString().contains(MELDUNG.toString()));
        }
    }
}
