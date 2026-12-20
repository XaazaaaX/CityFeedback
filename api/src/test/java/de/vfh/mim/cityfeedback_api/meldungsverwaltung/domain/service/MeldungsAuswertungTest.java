package de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.service;

import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Kategorie;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Meldung;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.MeldungInhalt;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.MeldungsKriterium;
import de.vfh.mim.cityfeedback_api.meldungsverwaltung.domain.model.meldung.Status;
import de.vfh.mim.cityfeedback_api.shared.Id;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MeldungsAuswertung (Gruppierung, Reduktion, Aggregation)")
class MeldungsAuswertungTest {

    private static final UUID MELDER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID STADT_A = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID STADT_B = UUID.fromString("00000000-0000-0000-0000-00000000000b");

    private static Meldung meldung(UUID stadtId, Kategorie kategorie, Status status) {
        return Meldung.rekonstruiere(Id.neu(), MeldungInhalt.of("Betreff", "Text"), kategorie, status,
                MELDER, stadtId, null, List.of());
    }

    /** Stadt A: 2x EINGEREICHT, 1x ERLEDIGT · Stadt B: 1x KOMMENTIERT, 1x ABGELEHNT. */
    private final List<Meldung> meldungen = List.of(
            meldung(STADT_A, Kategorie.VERKEHR, Status.EINGEREICHT),
            meldung(STADT_A, Kategorie.VERKEHR, Status.EINGEREICHT),
            meldung(STADT_A, Kategorie.UMWELT, Status.ERLEDIGT),
            meldung(STADT_B, Kategorie.UMWELT, Status.KOMMENTIERT),
            meldung(STADT_B, Kategorie.VERKEHR, Status.ABGELEHNT));

    @Test
    @DisplayName("gruppiert nach Stadt und darin nach Status")
    void gruppiertNachStadtUndStatus() {
        Map<UUID, Map<Status, Long>> ergebnis =
                MeldungsAuswertung.anzahlProStadtUndStatus(meldungen, MeldungsKriterium.alle());

        assertEquals(Map.of(
                STADT_A, Map.of(Status.EINGEREICHT, 2L, Status.ERLEDIGT, 1L),
                STADT_B, Map.of(Status.KOMMENTIERT, 1L, Status.ABGELEHNT, 1L)), ergebnis);
    }

    @Test
    @DisplayName("Status innerhalb einer Stadt stehen in Enum-Reihenfolge")
    void statusInEnumReihenfolge() {
        Map<UUID, Map<Status, Long>> ergebnis =
                MeldungsAuswertung.anzahlProStadtUndStatus(meldungen, MeldungsKriterium.alle());

        assertEquals(List.of(Status.KOMMENTIERT, Status.ABGELEHNT),
                List.copyOf(ergebnis.get(STADT_B).keySet()));
    }

    @Test
    @DisplayName("Kriterium filtert vor der Gruppierung")
    void kriteriumFiltertVorher() {
        Map<UUID, Map<Status, Long>> ergebnis = MeldungsAuswertung.anzahlProStadtUndStatus(
                meldungen, MeldungsKriterium.inStadt(STADT_A).und(MeldungsKriterium.offen()));

        assertEquals(Map.of(STADT_A, Map.of(Status.EINGEREICHT, 2L)), ergebnis);
    }

    @Test
    @DisplayName("gesamtAnzahl entspricht der Summe aller Gruppen")
    void gesamtAnzahl() {
        Map<UUID, Map<Status, Long>> gruppiert =
                MeldungsAuswertung.anzahlProStadtUndStatus(meldungen, MeldungsKriterium.alle());

        assertEquals(5L, MeldungsAuswertung.gesamtAnzahl(gruppiert));
    }

    @Test
    @DisplayName("häufigste Kategorie wird ermittelt")
    void haeufigsteKategorie() {
        assertEquals(Optional.of(Kategorie.VERKEHR),
                MeldungsAuswertung.haeufigsteKategorie(meldungen, MeldungsKriterium.alle()));
        assertEquals(Optional.of(Kategorie.UMWELT),
                MeldungsAuswertung.haeufigsteKategorie(meldungen, MeldungsKriterium.inStadt(STADT_B)
                        .und(MeldungsKriterium.mitStatus(Status.KOMMENTIERT))));
    }

    @Test
    @DisplayName("bei Gleichstand gewinnt die Kategorie, die im Enum zuerst steht")
    void haeufigsteKategorieBeiGleichstand() {
        assertEquals(Optional.of(Kategorie.VERKEHR),
                MeldungsAuswertung.haeufigsteKategorie(meldungen, MeldungsKriterium.inStadt(STADT_B)));
    }

    @Test
    @DisplayName("leere Eingabe ergibt leere Map, Summe 0 und leeres Optional")
    void leereEingabe() {
        Map<UUID, Map<Status, Long>> gruppiert =
                MeldungsAuswertung.anzahlProStadtUndStatus(List.of(), MeldungsKriterium.alle());

        assertTrue(gruppiert.isEmpty());
        assertEquals(0L, MeldungsAuswertung.gesamtAnzahl(gruppiert));
        assertTrue(MeldungsAuswertung.haeufigsteKategorie(List.of(), MeldungsKriterium.alle()).isEmpty());
    }
}
