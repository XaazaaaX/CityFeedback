package de.vfh.mim.cityfeedback_api.nutzerverwaltung.domain.model.shared;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Email (Value Object)")
class EmailTest {

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"test+filter@example.com", "anna@domain.co.uk", "a@b.com", "max.muster@stadt.de",
            "max_muster-1@stadt.de", "info@bad-homburg.de", "max@1a.de"})
    @DisplayName("akzeptiert gültige Sonderfälle")
    void akzeptiertGueltige(String email) {
        assertEquals(email, Email.of(email).value());
    }

    @ParameterizedTest(name = "\"{0}\"")
    @ValueSource(strings = {"max@stadt..de", "max@.stadt.de", "max@.com", "max@-stadt.de", "max@stadt-.de",
            ".max@stadt.de", "max.@stadt.de", "max..muster@stadt.de"})
    @DisplayName("lehnt falsch gesetzte Punkte und Bindestriche ab")
    void lehntFalschePunkteUndBindestricheAb(String email) {
        assertThrows(IllegalArgumentException.class, () -> Email.of(email));
    }
}
