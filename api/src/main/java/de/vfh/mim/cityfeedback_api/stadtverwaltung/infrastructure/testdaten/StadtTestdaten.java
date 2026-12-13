package de.vfh.mim.cityfeedback_api.stadtverwaltung.infrastructure.testdaten;

import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.stadt.Stadt;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.stadtverwaltung.domain.repository.StadtRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Legt im Profil {@code dev} die Städte für die lokalen Testdaten an.
 */
@Component
@Profile("dev")
@Order(1)
public class StadtTestdaten implements ApplicationRunner {

    static final String BRANDENBURG_AN_DER_HAVEL = "Brandenburg an der Havel";
    static final String POTSDAM = "Potsdam";
    static final String RATHENOW = "Rathenow";
    private static final UUID BRANDENBURG_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID POTSDAM_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID RATHENOW_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    private final StadtRepository repository;

    StadtTestdaten(StadtRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        repository.save(Stadt.rekonstruiere(Id.of(BRANDENBURG_ID), BRANDENBURG_AN_DER_HAVEL));
        repository.save(Stadt.rekonstruiere(Id.of(POTSDAM_ID), POTSDAM));
        repository.save(Stadt.rekonstruiere(Id.of(RATHENOW_ID), RATHENOW));
    }
}
