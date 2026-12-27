package de.vfh.mim.cityfeedback_api.benachrichtigung.application.service;

import de.vfh.mim.cityfeedback_api.benachrichtigung.application.exception.BenachrichtigungNichtGefundenException;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Benachrichtigung;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.BenachrichtigungsArt;
import de.vfh.mim.cityfeedback_api.benachrichtigung.domain.model.benachrichtigung.Nachricht;
import de.vfh.mim.cityfeedback_api.benachrichtigung.testsupport.BenachrichtigungRepositoryImSpeicher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BenachrichtigungService (Unit, Repository im Speicher)")
class BenachrichtigungServiceTest {

    private static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BEN = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final LocalDateTime ZEIT = LocalDateTime.of(2026, 12, 1, 10, 0);

    private BenachrichtigungRepositoryImSpeicher repository;
    private BenachrichtigungService service;

    @BeforeEach
    void setUp() {
        repository = new BenachrichtigungRepositoryImSpeicher();
        service = new BenachrichtigungService(repository);
    }

    private Benachrichtigung speichere(UUID empfaenger, LocalDateTime zeit) {
        Benachrichtigung b = Benachrichtigung.erstelle(empfaenger, UUID.randomUUID(), BenachrichtigungsArt.STATUS_GEAENDERT,
                Nachricht.of("Betreff", "Text"), zeit);
        repository.save(b);
        return b;
    }

    @Test
    @DisplayName("liefert nur die Benachrichtigungen des Empfängers, neueste zuerst")
    void nurEigene() {
        Benachrichtigung alt = speichere(ANNA, ZEIT);
        Benachrichtigung neu = speichere(ANNA, ZEIT.plusHours(1));
        speichere(BEN, ZEIT);

        assertEquals(List.of(neu, alt), service.benachrichtigungenFuer(ANNA));
    }

    @Test
    @DisplayName("liefert leere Liste für Bürger ohne Benachrichtigungen")
    void leer() {
        assertTrue(service.benachrichtigungenFuer(UUID.randomUUID()).isEmpty());
    }

    @Test
    @DisplayName("markiert als gelesen und speichert")
    void markieren() {
        Benachrichtigung b = speichere(ANNA, ZEIT);

        Benachrichtigung ergebnis = service.markiereAlsGelesen(b.getId().value());

        assertTrue(ergebnis.istGelesen());
        assertTrue(repository.findById(b.getId()).orElseThrow().istGelesen());
    }

    @Test
    @DisplayName("zählt nur ungelesene Benachrichtigungen")
    void anzahlUngelesen() {
        Benachrichtigung gelesen = speichere(ANNA, ZEIT);
        speichere(ANNA, ZEIT.plusHours(1));
        speichere(BEN, ZEIT);
        service.markiereAlsGelesen(gelesen.getId().value());

        assertEquals(1, service.anzahlUngelesen(ANNA));
    }

    @Test
    @DisplayName("unbekannte Id führt zu BenachrichtigungNichtGefundenException")
    void unbekannt() {
        UUID id = UUID.randomUUID();

        BenachrichtigungNichtGefundenException ex = assertThrows(BenachrichtigungNichtGefundenException.class,
                () -> service.markiereAlsGelesen(id));
        assertTrue(ex.getMessage().contains(id.toString()));
    }
}
