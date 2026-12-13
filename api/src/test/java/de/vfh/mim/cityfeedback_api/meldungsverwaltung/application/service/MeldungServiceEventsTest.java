package de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.AendereMeldungStatusCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.FuegeKommentarHinzuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.ReicheMeldungEinCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.WeiseBearbeiterZuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungEingereicht;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungKommentiert;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.event.MeldungStatusGeaendert;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.shared.Id;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.repository.MeldungRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MeldungService: Veröffentlichung der Domain Events")
class MeldungServiceEventsTest {

    private static final UUID MELDER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID STADT = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID BEARBEITER = UUID.fromString("00000000-0000-0000-0000-000000000002");

    /** Repository im Speicher, das mitschreibt, ob vor dem Veröffentlichen gespeichert wurde. */
    private final class RepositoryImSpeicher implements MeldungRepository {
        private final List<Meldung> meldungen = new ArrayList<>();

        @Override
        public void save(Meldung m) {
            meldungen.remove(m);
            meldungen.add(m);
            ablauf.add("gespeichert");
        }

        @Override
        public Optional<Meldung> findById(Id id) {
            return meldungen.stream().filter(m -> m.getId().equals(id)).findFirst();
        }

        @Override
        public List<Meldung> findAll() {
            return List.copyOf(meldungen);
        }

        @Override
        public List<Meldung> findByMelderId(UUID melderId) {
            return meldungen.stream().filter(m -> m.getMelderId().equals(melderId)).toList();
        }

        @Override
        public List<Meldung> findByStadtId(UUID stadtId) {
            return meldungen.stream().filter(m -> m.getStadtId().equals(stadtId)).toList();
        }
    }

    private final List<Object> veroeffentlicht = new ArrayList<>();
    private final List<String> ablauf = new ArrayList<>();
    private MeldungService service;

    @BeforeEach
    void setUp() {
        service = new MeldungService(new RepositoryImSpeicher(), event -> {
            veroeffentlicht.add(event);
            ablauf.add("veroeffentlicht");
        });
    }

    private Meldung einreichen() {
        return service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER, STADT, Kategorie.UMWELT, "Müll", "Im Park"));
    }

    @Test
    @DisplayName("Einreichen veröffentlicht MeldungEingereicht, und zwar erst nach dem Speichern")
    void einreichen_veroeffentlichtNachSpeichern() {
        einreichen();

        assertEquals(1, veroeffentlicht.size());
        assertInstanceOf(MeldungEingereicht.class, veroeffentlicht.getFirst());
        assertEquals(List.of("gespeichert", "veroeffentlicht"), ablauf);
    }

    @Test
    @DisplayName("Bearbeiter zuweisen veröffentlicht MeldungStatusGeaendert")
    void zuweisen() {
        Meldung m = einreichen();
        veroeffentlicht.clear();

        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(m.getId().value(), BEARBEITER));

        MeldungStatusGeaendert e = assertInstanceOf(MeldungStatusGeaendert.class, veroeffentlicht.getFirst());
        assertEquals("IN_BEARBEITUNG", e.neuerStatus());
    }

    @Test
    @DisplayName("Kommentieren veröffentlicht MeldungKommentiert")
    void kommentieren() {
        Meldung m = einreichen();
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(m.getId().value(), BEARBEITER));
        veroeffentlicht.clear();

        service.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(m.getId().value(), BEARBEITER, "Info", "Wird erledigt"));

        assertEquals(1, veroeffentlicht.size());
        assertInstanceOf(MeldungKommentiert.class, veroeffentlicht.getFirst());
    }

    @Test
    @DisplayName("Erledigen veröffentlicht MeldungStatusGeaendert nach ERLEDIGT")
    void erledigen() {
        Meldung m = einreichen();
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(m.getId().value(), BEARBEITER));
        service.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(m.getId().value(), BEARBEITER, "Info", "Wird erledigt"));
        veroeffentlicht.clear();

        service.aendereStatus(new AendereMeldungStatusCommand(m.getId().value(), Status.ERLEDIGT));

        MeldungStatusGeaendert e = assertInstanceOf(MeldungStatusGeaendert.class, veroeffentlicht.getFirst());
        assertEquals("ERLEDIGT", e.neuerStatus());
    }

    @Test
    @DisplayName("ein fehlgeschlagener Anwendungsfall veröffentlicht nichts")
    void fehlerOhneEvent() {
        Meldung m = einreichen();
        veroeffentlicht.clear();

        assertThrows(IllegalStateException.class,
                () -> service.aendereStatus(new AendereMeldungStatusCommand(m.getId().value(), Status.ERLEDIGT)));

        assertTrue(veroeffentlicht.isEmpty());
    }

    @Test
    @DisplayName("Events werden nur einmal veröffentlicht, auch bei weiteren Aufrufen")
    void keineDoppeltenEvents() {
        Meldung m = einreichen();
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(m.getId().value(), BEARBEITER));

        assertEquals(2, veroeffentlicht.size());
    }
}
