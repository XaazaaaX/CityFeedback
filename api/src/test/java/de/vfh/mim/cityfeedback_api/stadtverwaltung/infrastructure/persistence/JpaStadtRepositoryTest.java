package de.vfh.mim.cityfeedback_api.stadtverwaltung.infrastructure.persistence;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt.Stadt;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository.StadtRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("JpaStadtRepository (H2)")
class JpaStadtRepositoryTest {

    @Autowired
    private StadtRepository repository;

    @Test
    @DisplayName("speichert Städte und liefert sie alphabetisch sortiert")
    void speichernUndSortiertLaden() {
        Stadt potsdam = Stadt.erstelle("Potsdam");
        Stadt berlin = Stadt.erstelle("Berlin");
        repository.save(potsdam);
        repository.save(berlin);

        List<Stadt> staedte = repository.findAll();

        assertEquals(List.of(berlin, potsdam), staedte);
        assertTrue(staedte.contains(potsdam));
    }
}
