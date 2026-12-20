package de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.service;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.AendereMeldungStatusCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.FuegeKommentarHinzuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.ReicheMeldungEinCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.command.WeiseBearbeiterZuCommand;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.application.exception.MeldungNichtGefundenException;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.MeldungsStatistik;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import de.vfh.mim.cityfeedback_api.shared.Id;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.repository.MeldungRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MeldungService (Unit, Repository im Speicher)")
class MeldungServiceTest {

    private static class RepositoryImSpeicher implements MeldungRepository {
        private final List<Meldung> meldungen = new ArrayList<>();

        @Override
        public void save(Meldung m) {
            meldungen.remove(m);
            meldungen.add(m);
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

    private RepositoryImSpeicher repository;
    private MeldungService service;

    private static final UUID MELDER_1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID MELDER_2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID BEARBEITER_1 = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID BEARBEITER_2 = UUID.fromString("00000000-0000-0000-0000-000000000004");
    private static final UUID STADT_1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID STADT_2 = UUID.fromString("00000000-0000-0000-0000-000000000002");

    private Meldung basisMeldung;

    /**
     * Es existiert mindestens eine offene Meldung zu Beginn der Tests
     */
    @BeforeEach
    void setUp() {
        repository = new RepositoryImSpeicher();
        service = new MeldungService(repository, event -> { });
        basisMeldung = service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_1, STADT_1, Kategorie.VERKEHR, "Schlagloch", "Vor der Schule"));
    }

    @Test
    @DisplayName("alleMeldungen liefert alle eingereichten Meldungen")
    void alleMeldungen() {
        List<Meldung> alle = service.alleMeldungen();

        assertEquals(1, alle.size());
        assertEquals(basisMeldung, alle.getFirst());
    }

    @Test
    @DisplayName("alleOffenenMeldungen liefert alle nicht abgeschlossenen Meldungen")
    void alleOffenenMeldungen() {
        //erstellt eine zweite Meldung, die direkt abgeschlossen wird!
        Meldung erledigteMeldung = service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_1, Kategorie.UMWELT, "Müllablagerung", "Im Park"));
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(
                erledigteMeldung.getId().value(), BEARBEITER_1));
        service.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(
                erledigteMeldung.getId().value(), BEARBEITER_1, "Erledigt", "Wurde entfernt."));
        service.aendereStatus(new AendereMeldungStatusCommand(
                erledigteMeldung.getId().value(), Status.ERLEDIGT));

        List<Meldung> alleOffenen = service.alleOffenenMeldungen();

        assertEquals(1, alleOffenen.size());
        assertEquals(basisMeldung, alleOffenen.getFirst());
    }

    @Test
    @DisplayName("findeMeldung findet existierende Meldung")
    void findeMeldungGefunden() {
        Meldung gefunden = service.findeMeldung(basisMeldung.getId().value());

        assertEquals(basisMeldung, gefunden);
    }

    @Test
    @DisplayName("findeMeldung wirft Exception wenn nicht vorhanden")
    void findeMeldungNichtGefunden() {
        UUID unbekannt = UUID.randomUUID();

        assertThrows(MeldungNichtGefundenException.class, () -> service.findeMeldung(unbekannt));
    }

    @Test
    @DisplayName("findeMeldungenZuBuerger filtert nach melderId")
    void findeMeldungenZuBuerger() {
        service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_2, Kategorie.UMWELT, "Müllablagerung", "Im Stadtpark"));

        List<Meldung> buerger1Meldungen = service.findeMeldungenZuBuerger(MELDER_1);
        List<Meldung> buerger2Meldungen = service.findeMeldungenZuBuerger(MELDER_2);

        assertEquals(1, buerger1Meldungen.size());
        assertEquals(basisMeldung, buerger1Meldungen.getFirst());
        assertEquals(1, buerger2Meldungen.size());
        assertEquals("Müllablagerung", buerger2Meldungen.getFirst().getInhalt().betreff());
    }

    @Test
    @DisplayName("findeMeldungenZuStadt filtert Meldungen nach der Stadt")
    void findeMeldungenZuStadt() {
        Meldung zweiteStadt = service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_2, Kategorie.UMWELT, "Müllablagerung", "Im Stadtpark"));

        assertEquals(List.of(basisMeldung), service.findeMeldungenZuStadt(STADT_1));
        assertEquals(List.of(zweiteStadt), service.findeMeldungenZuStadt(STADT_2));
    }

    @Test
    @DisplayName("reicheMeldungEin speichert neue Meldung im Status EINGEREICHT")
    void reicheMeldungEinErfolgreich() {
        Meldung m = service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_1, STADT_1, Kategorie.INFRASTRUKTUR, "Laterne defekt", "Flackert nachts"));

        assertNotNull(m.getId());
        assertEquals(Status.EINGEREICHT, m.getStatus());
        assertEquals(2, service.alleMeldungen().size());
    }

    @Test
    @DisplayName("weiseBearbeiterZu weist Bearbeiter zu und ändert Status auf IN_BEARBEITUNG")
    void weiseBearbeiterZuErfolgreich() {
        Meldung aktualisiert = service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(
                basisMeldung.getId().value(), BEARBEITER_1));

        assertEquals(Status.IN_BEARBEITUNG, aktualisiert.getStatus());
        assertEquals(BEARBEITER_1, aktualisiert.getBearbeiterId());
    }

    @Test
    @DisplayName("hebeBearbeiterZuordnungAuf speichert Meldung wieder als offen")
    void hebeBearbeiterZuordnungAufErfolgreich() {
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(basisMeldung.getId().value(), BEARBEITER_1));
        service.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(
                basisMeldung.getId().value(), BEARBEITER_1, "Stand", "Wird geprüft."));

        Meldung aktualisiert = service.hebeBearbeiterZuordnungAuf(basisMeldung.getId().value());

        assertEquals(Status.KOMMENTIERT, aktualisiert.getStatus());
        assertNull(aktualisiert.getBearbeiterId());
        assertEquals(1, aktualisiert.getKommentare().size());
        assertEquals(aktualisiert, service.findeMeldung(basisMeldung.getId().value()));

        Meldung neuZugeordnet = service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(
                basisMeldung.getId().value(), BEARBEITER_2));
        assertEquals(Status.KOMMENTIERT, neuZugeordnet.getStatus());
        assertEquals(BEARBEITER_2, neuZugeordnet.getBearbeiterId());
    }

    @Test
    @DisplayName("fuegeKommentarHinzu fügt Kommentar hinzu und ändert Status auf KOMMENTIERT")
    void fuegeKommentarHinzuErfolgreich() {
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(basisMeldung.getId().value(), BEARBEITER_1));

        Meldung kommentiert = service.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(
                basisMeldung.getId().value(), BEARBEITER_1, "Rückfrage", "Welche Laternen-Nummer?"));

        assertEquals(Status.KOMMENTIERT, kommentiert.getStatus());
        assertEquals(1, kommentiert.getKommentare().size());
        assertEquals("Rückfrage", kommentiert.getKommentare().getFirst().betreff());
    }

    @Test
    @DisplayName("aendereStatus auf ERLEDIGT oder ABGELEHNT funktioniert nach Kommentierung")
    void aendereStatusErledigt() {
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(basisMeldung.getId().value(), BEARBEITER_1));
        service.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(
                basisMeldung.getId().value(), BEARBEITER_1, "Erledigt", "Laterne repariert."));

        Meldung erledigt = service.aendereStatus(new AendereMeldungStatusCommand(
                basisMeldung.getId().value(), Status.ERLEDIGT));

        assertEquals(Status.ERLEDIGT, erledigt.getStatus());
    }

    @Test
    @DisplayName("aendereStatus auf ungültige Zielstati wirft IllegalArgumentException")
    void aendereStatusUngueltig() {
        assertThrows(IllegalArgumentException.class, () ->
                service.aendereStatus(new AendereMeldungStatusCommand(
                        basisMeldung.getId().value(), Status.EINGEREICHT)));
    }

    // --- Auswertung (Übung 7) ----------------------------------------------

    /** Bringt eine Meldung über die Fachmethoden in den Status ERLEDIGT oder ABGELEHNT. */
    private Meldung schliesseAb(Meldung meldung, Status zielStatus) {
        UUID id = meldung.getId().value();
        service.weiseBearbeiterZu(new WeiseBearbeiterZuCommand(id, BEARBEITER_1));
        service.fuegeKommentarHinzu(new FuegeKommentarHinzuCommand(id, BEARBEITER_1, "Stand", "Abschluss"));
        return service.aendereStatus(new AendereMeldungStatusCommand(id, zielStatus));
    }

    @Test
    @DisplayName("erstelleStatistik ohne Filter zählt alle Meldungen pro Stadt und Status")
    void erstelleStatistikOhneFilter() {
        service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_2, Kategorie.UMWELT, "Müllablagerung", "Im Stadtpark"));

        MeldungsStatistik statistik = service.erstelleStatistik(null, null, false);

        assertEquals(Map.of(
                STADT_1, Map.of(Status.EINGEREICHT, 1L),
                STADT_2, Map.of(Status.EINGEREICHT, 1L)), statistik.anzahlProStadtUndStatus());
        assertEquals(2L, statistik.gesamt());
    }

    @Test
    @DisplayName("erstelleStatistik mit Stadt und Kategorie zählt nur passende Meldungen")
    void erstelleStatistikMitStadtUndKategorie() {
        service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_1, Kategorie.UMWELT, "Müllablagerung", "Im Stadtpark"));
        service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_2, Kategorie.VERKEHR, "Ampel defekt", "Kreuzung Hauptstraße"));

        MeldungsStatistik statistik = service.erstelleStatistik(STADT_1, Kategorie.VERKEHR, false);

        assertEquals(Map.of(STADT_1, Map.of(Status.EINGEREICHT, 1L)), statistik.anzahlProStadtUndStatus());
        assertEquals(1L, statistik.gesamt());
        assertEquals(Optional.of(Kategorie.VERKEHR), statistik.haeufigsteKategorie());
    }

    @Test
    @DisplayName("erstelleStatistik mit nurOffene lässt erledigte und abgelehnte Meldungen weg")
    void erstelleStatistikNurOffene() {
        schliesseAb(service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_1, Kategorie.UMWELT, "Müllablagerung", "Im Stadtpark")), Status.ERLEDIGT);
        schliesseAb(service.reicheMeldungEin(new ReicheMeldungEinCommand(
                MELDER_2, STADT_1, Kategorie.UMWELT, "Laub", "Gehweg rutschig")), Status.ABGELEHNT);

        MeldungsStatistik alle = service.erstelleStatistik(null, null, false);
        MeldungsStatistik offene = service.erstelleStatistik(null, null, true);

        assertEquals(Map.of(STADT_1, Map.of(Status.EINGEREICHT, 1L, Status.ERLEDIGT, 1L, Status.ABGELEHNT, 1L)),
                alle.anzahlProStadtUndStatus());
        assertEquals(Optional.of(Kategorie.UMWELT), alle.haeufigsteKategorie());
        assertEquals(Map.of(STADT_1, Map.of(Status.EINGEREICHT, 1L)), offene.anzahlProStadtUndStatus());
        assertEquals(1L, offene.gesamt());
        assertEquals(Optional.of(Kategorie.VERKEHR), offene.haeufigsteKategorie());
    }

    @Test
    @DisplayName("erstelleStatistik ohne Treffer liefert leere Map, 0 und leeres Optional")
    void erstelleStatistikOhneTreffer() {
        MeldungsStatistik statistik = service.erstelleStatistik(STADT_2, null, false);

        assertTrue(statistik.anzahlProStadtUndStatus().isEmpty());
        assertEquals(0L, statistik.gesamt());
        assertTrue(statistik.haeufigsteKategorie().isEmpty());
    }
}
