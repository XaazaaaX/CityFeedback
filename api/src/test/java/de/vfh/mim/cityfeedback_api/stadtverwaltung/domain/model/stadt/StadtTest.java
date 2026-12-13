package de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.shared.Id;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Stadt")
class StadtTest {

    @Test
    @DisplayName("erstellt eine Stadt mit Id und bereinigtem Namen")
    void erstelltStadt() {
        Stadt stadt = Stadt.erstelle("  Potsdam  ");

        assertEquals("Potsdam", stadt.getName());
        assertNotNull(stadt.getId());
    }

    @Test
    @DisplayName("lehnt fehlende oder leere Namen ab")
    void validiertName() {
        assertThrows(NullPointerException.class, () -> Stadt.erstelle(null));
        assertThrows(IllegalArgumentException.class, () -> Stadt.erstelle("  "));
    }

    @Test
    @DisplayName("die Identität basiert auf der StadtId")
    void identitaetBasiertAufId() {
        UUID id = UUID.randomUUID();

        assertEquals(Stadt.rekonstruiere(Id.of(id), "Potsdam"), Stadt.rekonstruiere(Id.of(id), "Berlin"));
        assertNotEquals(Stadt.rekonstruiere(Id.of(id), "Potsdam"), Stadt.erstelle("Potsdam"));
    }
}
