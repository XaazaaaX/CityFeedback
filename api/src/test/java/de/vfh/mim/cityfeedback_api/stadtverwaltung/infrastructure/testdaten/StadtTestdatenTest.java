package de.vfh.mim.cityfeedback_api.stadtverwaltung.infrastructure.testdaten;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository.StadtRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("dev")
@DisplayName("Stadt-Testdaten im dev-Profil")
class StadtTestdatenTest {

    @Autowired
    private StadtRepository repository;

    @Test
    @DisplayName("drei Beispielstädte werden angelegt")
    void beispielstaedteVorhanden() {
        assertEquals(3, repository.findAll().size());
        assertTrue(repository.findAll().stream()
                .anyMatch(stadt -> stadt.getName().equals("Brandenburg an der Havel")));
        assertTrue(repository.findAll().stream()
                .anyMatch(stadt -> stadt.getName().equals("Potsdam")));
    }
}
