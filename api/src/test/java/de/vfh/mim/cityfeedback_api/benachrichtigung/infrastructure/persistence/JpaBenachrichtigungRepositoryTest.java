package de.vfh.mim.cityfeedback_api.benachrichtigung.infrastructure.persistence;

import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Nachricht;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.repository.BenachrichtigungRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("JpaBenachrichtigungRepository (H2)")
class JpaBenachrichtigungRepositoryTest {

    private static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BEN = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final LocalDateTime ZEIT = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Autowired
    private BenachrichtigungRepository repository;

    private Benachrichtigung speichere(UUID empfaenger, LocalDateTime zeit) {
        Benachrichtigung b = Benachrichtigung.erstelle(empfaenger, UUID.randomUUID(),
                BenachrichtigungsArt.STATUS_GEAENDERT, Nachricht.of("Betreff", "Text"), zeit);
        repository.save(b);
        return b;
    }

    @Test
    @DisplayName("findByEmpfaengerId liefert nur eigene Benachrichtigungen, neueste zuerst")
    void neuesteZuerst() {
        // bewusst weder auf- noch absteigend gespeichert
        Benachrichtigung mittlere = speichere(ANNA, ZEIT.plusHours(1));
        Benachrichtigung neueste = speichere(ANNA, ZEIT.plusHours(2));
        Benachrichtigung aelteste = speichere(ANNA, ZEIT);
        speichere(BEN, ZEIT.plusHours(3));

        assertEquals(List.of(neueste, mittlere, aelteste), repository.findByEmpfaengerId(ANNA));
    }
}
