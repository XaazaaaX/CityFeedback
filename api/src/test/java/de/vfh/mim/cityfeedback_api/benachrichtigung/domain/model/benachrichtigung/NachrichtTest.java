package de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Nachricht (Value Object)")
class NachrichtTest {

    @Test
    @DisplayName("entfernt Leerzeichen am Rand")
    void trimmt() {
        Nachricht n = Nachricht.of("  Betreff ", " Text  ");

        assertEquals("Betreff", n.betreff());
        assertEquals("Text", n.text());
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"", "  ", "\t"})
    @DisplayName("lehnt leere Werte ab")
    void leer(String wert) {
        assertThrows(IllegalArgumentException.class, () -> Nachricht.of(wert, "Text"));
        assertThrows(IllegalArgumentException.class, () -> Nachricht.of("Betreff", wert));
    }

    @Test
    @DisplayName("lehnt null ab")
    void nullWerte() {
        assertThrows(NullPointerException.class, () -> Nachricht.of(null, "Text"));
        assertThrows(NullPointerException.class, () -> Nachricht.of("Betreff", null));
    }

    @Test
    @DisplayName("prüft die Maximallängen")
    void maxLaenge() {
        assertDoesNotThrow(() -> Nachricht.of("b".repeat(Nachricht.MAX_BETREFF), "t".repeat(Nachricht.MAX_TEXT)));
        assertThrows(IllegalArgumentException.class, () -> Nachricht.of("b".repeat(Nachricht.MAX_BETREFF + 1), "Text"));
        assertThrows(IllegalArgumentException.class, () -> Nachricht.of("Betreff", "t".repeat(Nachricht.MAX_TEXT + 1)));
    }

    @Test
    @DisplayName("ist über ihre Werte gleich")
    void wertgleichheit() {
        assertEquals(Nachricht.of("A", "B"), Nachricht.of(" A ", " B "));
        assertNotEquals(Nachricht.of("A", "B"), Nachricht.of("A", "C"));
    }
}
